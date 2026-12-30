package dev.expensesplitter.common;

public enum AuditEvent {
    USER_REGISTERED(false),
    LOGIN_SUCCEEDED(false),
    LOGIN_FAILED(true),
    REFRESH_TOKEN_REUSED(true),
    RATE_LIMITED(true),
    LOGGED_OUT(false),
    MEMBER_ADDED(false),
    MEMBER_REMOVED(false),
    EXPENSE_CREATED(false),
    EXPENSE_UPDATED(false),
    EXPENSE_DELETED(false),
    SETTLEMENT_RECORDED(false),
    SETTLEMENT_REVERSED(false),
    ACCESS_DENIED(true);

    private final boolean suspicious;

    AuditEvent(boolean suspicious) {
        this.suspicious = suspicious;
    }

    boolean isSuspicious() {
        return suspicious;
    }
}
