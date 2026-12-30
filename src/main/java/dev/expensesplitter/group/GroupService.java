package dev.expensesplitter.group;

import dev.expensesplitter.common.AuditLog;
import dev.expensesplitter.common.AuditEvent;
import dev.expensesplitter.common.ApiErrors;
import dev.expensesplitter.common.PageResponse;
import dev.expensesplitter.user.User;
import dev.expensesplitter.user.UserRepository;
import java.time.Clock;
import java.util.Currency;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GroupService {

    static final int MAX_MEMBERS = 50;

    private final GroupRepository groups;
    private final GroupMemberRepository members;
    private final GroupAccess access;
    private final UserRepository users;
    private final Clock clock;
    private final MemberBalances balances;
    private final AuditLog audit;

    public GroupService(GroupRepository groups, GroupMemberRepository members, GroupAccess access,
            UserRepository users, Clock clock, MemberBalances balances, AuditLog audit) {
        this.groups = groups;
        this.members = members;
        this.access = access;
        this.users = users;
        this.clock = clock;
        this.balances = balances;
        this.audit = audit;
    }

    @Transactional
    public GroupResponse create(UUID userId, CreateGroupRequest request) {
        requireCurrency(request.currency());
        ExpenseGroup group = groups.save(new ExpenseGroup(request.name().strip(), request.currency(), clock.instant()));
        members.save(new GroupMember(group.getId(), userId, GroupRole.OWNER, clock.instant()));
        return describe(group);
    }

    @Transactional(readOnly = true)
    public PageResponse<GroupSummary> list(UUID userId, int page, int size) {
        return PageResponse.from(groups.findAllForUser(userId, PageRequest.of(page, size)), GroupSummary::from);
    }

    @Transactional(readOnly = true)
    public GroupResponse get(UUID userId, UUID groupId) {
        return describe(access.requireGroup(groupId, userId));
    }

    @Transactional
    public GroupResponse addMember(UUID userId, UUID groupId, AddMemberRequest request) {
        ExpenseGroup group = access.lock(groupId, userId);
        requireOwner(groupId, userId);
        User user = users.findByEmail(request.email().strip().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> ApiErrors.of(HttpStatus.NOT_FOUND, "No user with that email"));
        if (members.existsByGroupIdAndUserId(groupId, user.getId())) {
            throw ApiErrors.of(HttpStatus.CONFLICT, "User is already a member");
        }
        if (members.countByGroupId(groupId) >= MAX_MEMBERS) {
            throw ApiErrors.of(HttpStatus.CONFLICT, "Group is full");
        }
        members.save(new GroupMember(groupId, user.getId(), GroupRole.MEMBER, clock.instant()));
        audit.record(AuditEvent.MEMBER_ADDED, groupId + ":" + user.getId());
        return describe(group);
    }

    @Transactional
    public void removeMember(UUID userId, UUID groupId, UUID memberId) {
        access.lock(groupId, userId);
        if (!userId.equals(memberId)) {
            requireOwner(groupId, userId);
        }
        GroupMember member = members.findByGroupIdAndUserId(groupId, memberId)
                .orElseThrow(() -> ApiErrors.of(HttpStatus.NOT_FOUND, "Member not found"));
        if (member.getRole() == GroupRole.OWNER) {
            throw ApiErrors.of(HttpStatus.CONFLICT, "The owner cannot leave the group");
        }
        if (balances.balanceOf(groupId, memberId) != 0) {
            throw ApiErrors.of(HttpStatus.CONFLICT, "Settle the balance before removing this member");
        }
        members.delete(member);
        audit.record(AuditEvent.MEMBER_REMOVED, groupId + ":" + memberId);
    }

    private void requireOwner(UUID groupId, UUID userId) {
        if (access.requireMember(groupId, userId).getRole() != GroupRole.OWNER) {
            throw ApiErrors.of(HttpStatus.FORBIDDEN, "Only the group owner can do this");
        }
    }

    private void requireCurrency(String code) {
        boolean known = Currency.getAvailableCurrencies().stream()
                .anyMatch(currency -> currency.getCurrencyCode().equals(code));
        if (!known) {
            throw ApiErrors.of(HttpStatus.BAD_REQUEST, "Unknown currency");
        }
    }

    private GroupResponse describe(ExpenseGroup group) {
        List<GroupMember> current = members.findByGroupIdOrderByJoinedAt(group.getId());
        Map<UUID, String> names = users.findAllById(current.stream().map(GroupMember::getUserId).toList()).stream()
                .collect(Collectors.toMap(User::getId, User::getDisplayName));
        List<MemberResponse> described = current.stream()
                .map(member -> new MemberResponse(member.getUserId(), names.get(member.getUserId()), member.getRole()))
                .toList();
        return new GroupResponse(group.getId(), group.getName(), group.getCurrency(), described);
    }
}
