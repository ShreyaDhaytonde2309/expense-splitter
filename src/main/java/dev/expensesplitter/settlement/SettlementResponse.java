package dev.expensesplitter.settlement;

import java.time.Instant;
import java.util.UUID;

public record SettlementResponse(UUID id, UUID fromUserId, UUID toUserId, long amountMinor, Instant createdAt) {

    static SettlementResponse from(Settlement settlement) {
        return new SettlementResponse(settlement.getId(), settlement.getFromUser(), settlement.getToUser(),
                settlement.getAmountMinor(), settlement.getCreatedAt());
    }
}
