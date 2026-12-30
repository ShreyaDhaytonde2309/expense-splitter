package dev.expensesplitter.group;

import java.util.UUID;

public record MemberResponse(UUID userId, String displayName, GroupRole role) {
}
