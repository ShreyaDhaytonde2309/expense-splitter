package dev.expensesplitter.expense;

import dev.expensesplitter.common.CurrentUser;
import dev.expensesplitter.common.PageResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/groups/{groupId}/expenses")
public class ExpenseController {

    private final ExpenseService expenses;

    public ExpenseController(ExpenseService expenses) {
        this.expenses = expenses;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    ExpenseResponse create(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID groupId,
            @RequestHeader("Idempotency-Key") @Size(min = 8, max = 100) String idempotencyKey,
            @Valid @RequestBody CreateExpenseRequest request) {
        return expenses.create(CurrentUser.id(jwt), groupId, idempotencyKey, request);
    }

    @GetMapping
    PageResponse<ExpenseResponse> list(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID groupId,
            @RequestParam(defaultValue = "0") @Min(0) @Max(10_000) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return expenses.list(CurrentUser.id(jwt), groupId, page, size);
    }

    @GetMapping("/{expenseId}")
    ExpenseResponse get(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID groupId, @PathVariable UUID expenseId) {
        return expenses.get(CurrentUser.id(jwt), groupId, expenseId);
    }

    @PutMapping("/{expenseId}")
    ExpenseResponse update(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID groupId, @PathVariable UUID expenseId,
            @Valid @RequestBody UpdateExpenseRequest request) {
        return expenses.update(CurrentUser.id(jwt), groupId, expenseId, request);
    }

    @DeleteMapping("/{expenseId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID groupId, @PathVariable UUID expenseId) {
        expenses.delete(CurrentUser.id(jwt), groupId, expenseId);
    }
}
