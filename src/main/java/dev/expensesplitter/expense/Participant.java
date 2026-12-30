package dev.expensesplitter.expense;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.util.UUID;

public record Participant(@NotNull UUID userId, @PositiveOrZero Long value) {
}
