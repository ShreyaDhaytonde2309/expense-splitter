package dev.expensesplitter.settlement;

import java.util.UUID;

public record Transfer(UUID fromUserId, UUID toUserId, long amountMinor) {
}
