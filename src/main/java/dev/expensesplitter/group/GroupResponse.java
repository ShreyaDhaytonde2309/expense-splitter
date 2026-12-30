package dev.expensesplitter.group;

import java.util.List;
import java.util.UUID;

public record GroupResponse(UUID id, String name, String currency, List<MemberResponse> members) {
}
