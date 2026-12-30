package dev.expensesplitter.settlement;

import java.util.UUID;

public record UserTotal(UUID userId, long total) {
}
