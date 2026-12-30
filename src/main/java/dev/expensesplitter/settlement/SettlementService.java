package dev.expensesplitter.settlement;

import dev.expensesplitter.common.AuditLog;
import dev.expensesplitter.common.AuditEvent;
import dev.expensesplitter.common.ApiErrors;
import dev.expensesplitter.common.PageResponse;
import dev.expensesplitter.common.Sha256;
import dev.expensesplitter.group.GroupAccess;
import java.time.Clock;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SettlementService {

    private final SettlementRepository settlements;
    private final BalanceService balances;
    private final GroupAccess access;
    private final Clock clock;
    private final AuditLog audit;

    public SettlementService(SettlementRepository settlements, BalanceService balances, GroupAccess access,
            Clock clock, AuditLog audit) {
        this.settlements = settlements;
        this.balances = balances;
        this.access = access;
        this.clock = clock;
        this.audit = audit;
    }

    @Transactional
    public List<Balance> balances(UUID userId, UUID groupId) {
        access.lock(groupId, userId);
        return balances.balances(groupId).entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> new Balance(entry.getKey(), entry.getValue()))
                .toList();
    }

    @Transactional
    public List<Transfer> plan(UUID userId, UUID groupId) {
        access.lock(groupId, userId);
        return DebtSimplifier.simplify(balances.balances(groupId));
    }

    @Transactional(readOnly = true)
    public PageResponse<SettlementResponse> list(UUID userId, UUID groupId, int page, int size) {
        access.requireMember(groupId, userId);
        return PageResponse.from(settlements.findByGroupIdOrderByCreatedAtDesc(groupId, PageRequest.of(page, size)),
                SettlementResponse::from);
    }

    @Transactional
    public SettlementResponse record(UUID userId, UUID groupId, String idempotencyKey, SettlementRequest request) {
        access.lock(groupId, userId);
        String hash = Sha256.hex(groupId + "\n" + request);
        Settlement existing = settlements.findByCreatedByAndIdempotencyKey(userId, idempotencyKey).orElse(null);
        if (existing != null) {
            if (!existing.getRequestHash().equals(hash)) {
                throw ApiErrors.of(HttpStatus.CONFLICT, "Idempotency key was already used");
            }
            return SettlementResponse.from(existing);
        }
        validate(userId, groupId, request);
        Transfer transfer = new Transfer(request.fromUserId(), request.toUserId(), request.amountMinor());
        Settlement saved = settlements.saveAndFlush(
                new Settlement(groupId, transfer, userId, clock.instant(), idempotencyKey, hash));
        audit.record(AuditEvent.SETTLEMENT_RECORDED, saved.getId());
        return SettlementResponse.from(saved);
    }

    private void validate(UUID userId, UUID groupId, SettlementRequest request) {
        if (!userId.equals(request.fromUserId()) && !userId.equals(request.toUserId())) {
            throw ApiErrors.of(HttpStatus.FORBIDDEN, "You can only record payments that you made or received");
        }
        access.requireParticipant(groupId, request.fromUserId());
        access.requireParticipant(groupId, request.toUserId());
        Map<UUID, Long> current = balances.balances(groupId);
        long debt = -current.getOrDefault(request.fromUserId(), 0L);
        long credit = current.getOrDefault(request.toUserId(), 0L);
        if (request.amountMinor() > Math.min(debt, credit)) {
            throw ApiErrors.of(HttpStatus.CONFLICT, "Amount is more than what is currently owed");
        }
    }
}
