package dev.expensesplitter.settlement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class DebtSimplifierTest {

    private static final UUID FIRST = new UUID(0, 1);
    private static final UUID SECOND = new UUID(0, 2);
    private static final UUID THIRD = new UUID(0, 3);
    private static final UUID FOURTH = new UUID(0, 4);

    @Test
    void clearsEveryBalanceWithAtMostOnePaymentLessThanPeople() {
        Map<UUID, Long> balances = Map.of(FIRST, 700L, SECOND, -200L, THIRD, -400L, FOURTH, -100L);

        var transfers = DebtSimplifier.simplify(balances);

        Map<UUID, Long> remaining = new HashMap<>(balances);
        transfers.forEach(transfer -> {
            remaining.merge(transfer.fromUserId(), transfer.amountMinor(), Long::sum);
            remaining.merge(transfer.toUserId(), -transfer.amountMinor(), Long::sum);
        });
        assertThat(remaining.values()).containsOnly(0L);
        assertThat(transfers).hasSizeLessThanOrEqualTo(3);
    }

    @Test
    void settledGroupNeedsNoPayments() {
        assertThat(DebtSimplifier.simplify(Map.of(FIRST, 0L, SECOND, 0L))).isEmpty();
    }

    @Test
    void unbalancedInputIsRejected() {
        assertThatThrownBy(() -> DebtSimplifier.simplify(Map.of(FIRST, 1L)))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
