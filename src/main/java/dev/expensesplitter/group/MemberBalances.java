package dev.expensesplitter.group;

import java.util.UUID;

public interface MemberBalances {

    long balanceOf(UUID groupId, UUID userId);
}
