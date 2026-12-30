package dev.expensesplitter.settlement;

import dev.expensesplitter.group.MemberBalances;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BalanceService implements MemberBalances {

    private final LedgerRepository ledger;

    public BalanceService(LedgerRepository ledger) {
        this.ledger = ledger;
    }

    @Override
    @Transactional
    public long balanceOf(UUID groupId, UUID userId) {
        return balances(groupId).getOrDefault(userId, 0L);
    }

    @Transactional
    public Map<UUID, Long> balances(UUID groupId) {
        Map<UUID, Long> balances = new HashMap<>();
        add(balances, ledger.paid(groupId), 1);
        add(balances, ledger.owed(groupId), -1);
        add(balances, ledger.sent(groupId), 1);
        add(balances, ledger.received(groupId), -1);
        return balances;
    }

    private void add(Map<UUID, Long> balances, List<UserTotal> totals, int sign) {
        totals.forEach(total -> balances.merge(total.userId(), sign * total.total(), Math::addExact));
    }
}
