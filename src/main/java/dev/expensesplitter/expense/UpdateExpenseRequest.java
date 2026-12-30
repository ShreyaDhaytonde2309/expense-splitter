package dev.expensesplitter.expense;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record UpdateExpenseRequest(@NotNull Long version, @NotNull @Valid CreateExpenseRequest expense) {
}
