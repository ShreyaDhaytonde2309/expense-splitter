package dev.expensesplitter.expense;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class SplitCalculatorTest {

    private static final UUID FIRST = new UUID(0, 1);
    private static final UUID SECOND = new UUID(0, 2);
    private static final UUID THIRD = new UUID(0, 3);

    @Test
    void equalSplitHandsOutLeftoverUnits() {
        var shares = SplitCalculator.split(100, SplitType.EQUAL, List.of(of(THIRD), of(FIRST), of(SECOND)));

        assertThat(shares).containsEntry(FIRST, 34L).containsEntry(SECOND, 33L).containsEntry(THIRD, 33L);
    }

    @Test
    void percentageSplitAddsUpToTheAmount() {
        var shares = SplitCalculator.split(101, SplitType.PERCENTAGE,
                List.of(new Participant(FIRST, 3333L), new Participant(SECOND, 3333L), new Participant(THIRD, 3334L)));

        assertThat(shares.values().stream().mapToLong(Long::longValue).sum()).isEqualTo(101);
    }

    @Test
    void exactSplitMustMatchTheAmount() {
        var participants = List.of(new Participant(FIRST, 40L), new Participant(SECOND, 50L));

        assertThatThrownBy(() -> SplitCalculator.split(100, SplitType.EXACT, participants))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void duplicateParticipantsAreRejected() {
        var participants = List.of(of(FIRST), of(FIRST));

        assertThatThrownBy(() -> SplitCalculator.split(100, SplitType.EQUAL, participants))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private static Participant of(UUID userId) {
        return new Participant(userId, null);
    }
}
