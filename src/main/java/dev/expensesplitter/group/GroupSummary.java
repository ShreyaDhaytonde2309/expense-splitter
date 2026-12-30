package dev.expensesplitter.group;

import java.util.UUID;

public record GroupSummary(UUID id, String name, String currency) {

    static GroupSummary from(ExpenseGroup group) {
        return new GroupSummary(group.getId(), group.getName(), group.getCurrency());
    }
}
