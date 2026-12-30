package dev.expensesplitter.group;

import dev.expensesplitter.common.AuditLog;
import dev.expensesplitter.common.AuditEvent;
import dev.expensesplitter.common.ApiErrors;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Component
public class GroupAccess {

    private final GroupRepository groups;
    private final GroupMemberRepository members;

    private final AuditLog audit;

    public GroupAccess(GroupRepository groups, GroupMemberRepository members, AuditLog audit) {
        this.groups = groups;
        this.members = members;
        this.audit = audit;
    }

    public GroupMember requireMember(UUID groupId, UUID userId) {
        return members.findByGroupIdAndUserId(groupId, userId).orElseThrow(() -> {
            audit.record(AuditEvent.ACCESS_DENIED, userId + ":" + groupId);
            return notFound();
        });
    }

    public ExpenseGroup requireGroup(UUID groupId, UUID userId) {
        requireMember(groupId, userId);
        return groups.findById(groupId).orElseThrow(this::notFound);
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public ExpenseGroup lock(UUID groupId, UUID userId) {
        requireMember(groupId, userId);
        ExpenseGroup group = groups.lockById(groupId).orElseThrow(this::notFound);
        requireMember(groupId, userId);
        return group;
    }

    public boolean isMember(UUID groupId, UUID userId) {
        return members.existsByGroupIdAndUserId(groupId, userId);
    }

    public void requireParticipant(UUID groupId, UUID userId) {
        if (!members.existsByGroupIdAndUserId(groupId, userId)) {
            throw ApiErrors.of(HttpStatus.BAD_REQUEST, "Every payer and participant must be a group member");
        }
    }

    private RuntimeException notFound() {
        return ApiErrors.of(HttpStatus.NOT_FOUND, "Group not found");
    }
}
