package dev.expensesplitter.expense;

import java.time.Instant;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

public record ExpenseResponse(UUID id, UUID paidBy, String description, long amountMinor, SplitType splitType,
        Map<UUID, Long> shares, UUID createdBy, Instant createdAt, long version) {

    static ExpenseResponse from(Expense expense) {
        return new ExpenseResponse(expense.getId(), expense.getPaidBy(), expense.getDescription(),
                expense.getAmountMinor(), expense.getSplitType(), new TreeMap<>(expense.getShares()),
                expense.getCreatedBy(), expense.getCreatedAt(), expense.getVersion());
    }
}
