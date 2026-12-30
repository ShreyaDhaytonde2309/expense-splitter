package dev.expensesplitter.settlement;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.UUID;

public record SettlementRequest(@NotNull UUID fromUserId, @NotNull UUID toUserId, @Positive long amountMinor) {
}
