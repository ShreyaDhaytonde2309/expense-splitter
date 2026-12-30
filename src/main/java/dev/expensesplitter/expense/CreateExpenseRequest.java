package dev.expensesplitter.expense;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.UUID;

public record CreateExpenseRequest(
        @NotNull UUID paidBy,
        @NotBlank @Size(max = 200) @Pattern(regexp = "\\P{Cntrl}*") String description,
        @Positive @Max(1_000_000_000_000L) long amountMinor,
        @NotNull SplitType splitType,
        @NotEmpty @Size(max = 50) List<@NotNull @Valid Participant> participants) {
}
