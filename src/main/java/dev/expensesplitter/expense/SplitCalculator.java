package dev.expensesplitter.expense;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class SplitCalculator {

    static final long FULL_PERCENTAGE = 10_000;

    private SplitCalculator() {
    }

    public static Map<UUID, Long> split(long amount, SplitType type, List<Participant> participants) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        if (participants.isEmpty()) {
            throw new IllegalArgumentException("At least one participant is required");
        }
        List<Participant> ordered = participants.stream()
                .sorted(Comparator.comparing(Participant::userId))
                .toList();
        if (ordered.stream().map(Participant::userId).distinct().count() != ordered.size()) {
            throw new IllegalArgumentException("Participants must be unique");
        }
        return switch (type) {
            case EQUAL -> equal(amount, ordered);
            case EXACT -> exact(amount, ordered);
            case PERCENTAGE -> percentage(amount, ordered);
        };
    }

    private static Map<UUID, Long> equal(long amount, List<Participant> participants) {
        long base = amount / participants.size();
        long remainder = amount % participants.size();
        Map<UUID, Long> shares = new LinkedHashMap<>();
        for (int index = 0; index < participants.size(); index++) {
            shares.put(participants.get(index).userId(), base + (index < remainder ? 1 : 0));
        }
        return shares;
    }

    private static Map<UUID, Long> exact(long amount, List<Participant> participants) {
        Map<UUID, Long> shares = new LinkedHashMap<>();
        requireTotal(participants, amount, "Exact shares must add up to the amount");
        participants.forEach(participant -> shares.put(participant.userId(), participant.value()));
        return shares;
    }

    private static Map<UUID, Long> percentage(long amount, List<Participant> participants) {
        requireTotal(participants, FULL_PERCENTAGE, "Percentages must add up to 10000 basis points");
        Map<UUID, Long> shares = new LinkedHashMap<>();
        long assigned = 0;
        for (Participant participant : participants) {
            long share = amount * participant.value() / FULL_PERCENTAGE;
            shares.put(participant.userId(), share);
            assigned += share;
        }
        List<Participant> byRemainder = new ArrayList<>(participants);
        byRemainder.sort(Comparator.comparingLong(
                (Participant participant) -> amount * participant.value() % FULL_PERCENTAGE).reversed());
        for (int index = 0; index < amount - assigned; index++) {
            shares.merge(byRemainder.get(index).userId(), 1L, Long::sum);
        }
        return shares;
    }

    private static void requireTotal(List<Participant> participants, long expected, String message) {
        long total = 0;
        for (Participant participant : participants) {
            Long value = participant.value();
            if (value == null || value < 0 || value > expected) {
                throw new IllegalArgumentException(message);
            }
            total += value;
        }
        if (total != expected) {
            throw new IllegalArgumentException(message);
        }
    }
}
