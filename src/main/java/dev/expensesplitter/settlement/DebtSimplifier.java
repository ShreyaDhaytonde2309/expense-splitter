package dev.expensesplitter.settlement;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.UUID;

public final class DebtSimplifier {

    private DebtSimplifier() {
    }

    public static List<Transfer> simplify(Map<UUID, Long> balances) {
        if (balances.values().stream().mapToLong(Long::longValue).sum() != 0) {
            throw new IllegalArgumentException("Balances must add up to zero");
        }
        Comparator<Position> largestFirst = Comparator.comparingLong(Position::amount).reversed()
                .thenComparing(Position::userId);
        PriorityQueue<Position> creditors = new PriorityQueue<>(largestFirst);
        PriorityQueue<Position> debtors = new PriorityQueue<>(largestFirst);
        balances.forEach((userId, balance) -> {
            if (balance > 0) {
                creditors.add(new Position(userId, balance));
            } else if (balance < 0) {
                debtors.add(new Position(userId, -balance));
            }
        });

        List<Transfer> transfers = new ArrayList<>();
        while (!debtors.isEmpty()) {
            Position debtor = debtors.poll();
            Position creditor = creditors.poll();
            long amount = Math.min(debtor.amount(), creditor.amount());
            transfers.add(new Transfer(debtor.userId(), creditor.userId(), amount));
            if (debtor.amount() > amount) {
                debtors.add(new Position(debtor.userId(), debtor.amount() - amount));
            }
            if (creditor.amount() > amount) {
                creditors.add(new Position(creditor.userId(), creditor.amount() - amount));
            }
        }
        return transfers;
    }

    private record Position(UUID userId, long amount) {
    }
}
