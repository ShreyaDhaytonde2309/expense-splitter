package dev.expensesplitter.group;

import dev.expensesplitter.auth.RateLimiter;
import dev.expensesplitter.common.CurrentUser;
import dev.expensesplitter.common.PageResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/groups")
public class GroupController {

    private static final int MEMBER_ADDS_PER_USER = 20;

    private final GroupService groups;
    private final RateLimiter limiter;

    public GroupController(GroupService groups, RateLimiter limiter) {
        this.groups = groups;
        this.limiter = limiter;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    GroupResponse create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CreateGroupRequest request) {
        return groups.create(CurrentUser.id(jwt), request);
    }

    @GetMapping
    PageResponse<GroupSummary> list(@AuthenticationPrincipal Jwt jwt,
            @RequestParam(defaultValue = "0") @Min(0) @Max(10_000) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return groups.list(CurrentUser.id(jwt), page, size);
    }

    @GetMapping("/{groupId}")
    GroupResponse get(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID groupId) {
        return groups.get(CurrentUser.id(jwt), groupId);
    }

    @PostMapping("/{groupId}/members")
    GroupResponse addMember(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID groupId,
            @Valid @RequestBody AddMemberRequest request) {
        limiter.check("members:" + CurrentUser.id(jwt), MEMBER_ADDS_PER_USER);
        return groups.addMember(CurrentUser.id(jwt), groupId, request);
    }

    @DeleteMapping("/{groupId}/members/{memberId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void removeMember(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID groupId, @PathVariable UUID memberId) {
        groups.removeMember(CurrentUser.id(jwt), groupId, memberId);
    }
}
