package dev.expensesplitter.group;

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

    public GroupAccess(GroupRepository groups, GroupMemberRepository members) {
        this.groups = groups;
        this.members = members;
    }

    public GroupMember requireMember(UUID groupId, UUID userId) {
        return members.findByGroupIdAndUserId(groupId, userId).orElseThrow(this::notFound);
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

    public void requireParticipant(UUID groupId, UUID userId) {
        if (!members.existsByGroupIdAndUserId(groupId, userId)) {
            throw ApiErrors.of(HttpStatus.BAD_REQUEST, "Every payer and participant must be a group member");
        }
    }

    private RuntimeException notFound() {
        return ApiErrors.of(HttpStatus.NOT_FOUND, "Group not found");
    }
}
