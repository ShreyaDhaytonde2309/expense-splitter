package dev.expensesplitter.settlement;

import java.util.UUID;

public record Balance(UUID userId, long amountMinor) {
}
