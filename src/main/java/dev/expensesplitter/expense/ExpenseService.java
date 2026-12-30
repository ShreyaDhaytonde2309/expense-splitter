package dev.expensesplitter.expense;

import dev.expensesplitter.common.AuditLog;
import dev.expensesplitter.common.AuditEvent;
import dev.expensesplitter.common.ApiErrors;
import dev.expensesplitter.common.PageResponse;
import dev.expensesplitter.common.Sha256;
import dev.expensesplitter.group.GroupAccess;
import dev.expensesplitter.group.GroupMember;
import dev.expensesplitter.group.GroupRole;
import java.time.Clock;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ExpenseService {

    private final ExpenseRepository expenses;
    private final GroupAccess access;
    private final Clock clock;
    private final AuditLog audit;

    public ExpenseService(ExpenseRepository expenses, GroupAccess access, Clock clock, AuditLog audit) {
        this.expenses = expenses;
        this.access = access;
        this.clock = clock;
        this.audit = audit;
    }

    @Transactional
    public ExpenseResponse create(UUID userId, UUID groupId, String idempotencyKey, CreateExpenseRequest request) {
        access.lock(groupId, userId);
        String hash = Sha256.hex(groupId + "\n" + request);
        Expense existing = expenses.findByCreatedByAndIdempotencyKey(userId, idempotencyKey).orElse(null);
        if (existing != null) {
            if (existing.isDeleted() || !existing.getRequestHash().equals(hash)) {
                throw ApiErrors.of(HttpStatus.CONFLICT, "Idempotency key was already used");
            }
            return ExpenseResponse.from(existing);
        }
        Expense expense = new Expense(groupId, userId, clock.instant(), idempotencyKey, hash);
        apply(expense, request);
        expenses.saveAndFlush(expense);
        audit.record(AuditEvent.EXPENSE_CREATED, expense.getId());
        return ExpenseResponse.from(expense);
    }

    @Transactional(readOnly = true)
    public PageResponse<ExpenseResponse> list(UUID userId, UUID groupId, int page, int size) {
        access.requireMember(groupId, userId);
        return PageResponse.from(
                expenses.findByGroupIdAndDeletedAtIsNullOrderByCreatedAtDesc(groupId, PageRequest.of(page, size)),
                ExpenseResponse::from);
    }

    @Transactional(readOnly = true)
    public ExpenseResponse get(UUID userId, UUID groupId, UUID expenseId) {
        access.requireMember(groupId, userId);
        return ExpenseResponse.from(find(groupId, expenseId));
    }

    @Transactional
    public ExpenseResponse update(UUID userId, UUID groupId, UUID expenseId, UpdateExpenseRequest request) {
        access.lock(groupId, userId);
        Expense expense = find(groupId, expenseId);
        requireEditable(userId, expense);
        if (expense.getVersion() != request.version()) {
            throw ApiErrors.of(HttpStatus.CONFLICT, "Expense was changed by someone else");
        }
        apply(expense, request.expense());
        expenses.flush();
        audit.record(AuditEvent.EXPENSE_UPDATED, expenseId);
        return ExpenseResponse.from(expense);
    }

    @Transactional
    public void delete(UUID userId, UUID groupId, UUID expenseId) {
        access.lock(groupId, userId);
        Expense expense = find(groupId, expenseId);
        requireEditable(userId, expense);
        expense.delete(clock.instant());
        audit.record(AuditEvent.EXPENSE_DELETED, expenseId);
    }

    private void apply(Expense expense, CreateExpenseRequest request) {
        UUID groupId = expense.getGroupId();
        Map<UUID, Long> shares = shares(request);
        Stream.concat(Stream.of(request.paidBy()), shares.keySet().stream())
                .forEach(userId -> access.requireParticipant(groupId, userId));
        expense.change(request.paidBy(), request.description().strip(), request.amountMinor(), request.splitType(),
                shares);
    }

    private Map<UUID, Long> shares(CreateExpenseRequest request) {
        try {
            return SplitCalculator.split(request.amountMinor(), request.splitType(), request.participants());
        } catch (IllegalArgumentException exception) {
            throw ApiErrors.of(HttpStatus.BAD_REQUEST, exception.getMessage());
        }
    }

    private Expense find(UUID groupId, UUID expenseId) {
        return expenses.findByIdAndGroupIdAndDeletedAtIsNull(expenseId, groupId)
                .orElseThrow(() -> ApiErrors.of(HttpStatus.NOT_FOUND, "Expense not found"));
    }

    private void requireEditable(UUID userId, Expense expense) {
        GroupMember member = access.requireMember(expense.getGroupId(), userId);
        if (!expense.getCreatedBy().equals(userId) && member.getRole() != GroupRole.OWNER) {
            throw ApiErrors.of(HttpStatus.FORBIDDEN, "Only the creator or group owner can change this expense");
        }
        Stream.concat(Stream.of(expense.getPaidBy()), expense.getShares().keySet().stream())
                .forEach(participant -> {
                    if (!access.isMember(expense.getGroupId(), participant)) {
                        throw ApiErrors.of(HttpStatus.CONFLICT,
                                "Add the former member back before changing this expense");
                    }
                });
    }
}
