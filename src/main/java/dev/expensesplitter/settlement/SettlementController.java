package dev.expensesplitter.settlement;

import org.springframework.web.bind.annotation.DeleteMapping;
import dev.expensesplitter.common.CurrentUser;
import dev.expensesplitter.common.PageResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/groups/{groupId}")
public class SettlementController {

    private final SettlementService settlements;

    public SettlementController(SettlementService settlements) {
        this.settlements = settlements;
    }

    @GetMapping("/balances")
    List<Balance> balances(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID groupId) {
        return settlements.balances(CurrentUser.id(jwt), groupId);
    }

    @GetMapping("/settlement-plan")
    List<Transfer> plan(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID groupId) {
        return settlements.plan(CurrentUser.id(jwt), groupId);
    }

    @GetMapping("/settlements")
    PageResponse<SettlementResponse> list(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID groupId,
            @RequestParam(defaultValue = "0") @Min(0) @Max(10_000) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return settlements.list(CurrentUser.id(jwt), groupId, page, size);
    }

    @PostMapping("/settlements")
    @ResponseStatus(HttpStatus.CREATED)
    SettlementResponse record(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID groupId,
            @RequestHeader("Idempotency-Key") @Size(min = 8, max = 100) String idempotencyKey,
            @Valid @RequestBody SettlementRequest request) {
        return settlements.record(CurrentUser.id(jwt), groupId, idempotencyKey, request);
    }

    @DeleteMapping("/settlements/{settlementId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void reverse(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID groupId, @PathVariable UUID settlementId) {
        settlements.reverse(CurrentUser.id(jwt), groupId, settlementId);
    }
}
