package dev.expensesplitter.settlement;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "settlements")
public class Settlement {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "group_id", nullable = false)
    private UUID groupId;

    @Column(name = "from_user", nullable = false)
    private UUID fromUser;

    @Column(name = "to_user", nullable = false)
    private UUID toUser;

    @Column(name = "amount_minor", nullable = false)
    private long amountMinor;

    @Column(name = "created_by", nullable = false)
    private UUID createdBy;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "idempotency_key", nullable = false)
    private String idempotencyKey;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "request_hash", nullable = false, length = 64)
    private String requestHash;

    @Column(name = "reversed_at")
    private Instant reversedAt;

    protected Settlement() {
    }

    Settlement(UUID groupId, Transfer transfer, UUID createdBy, Instant createdAt, String idempotencyKey,
            String requestHash) {
        this.groupId = groupId;
        this.fromUser = transfer.fromUserId();
        this.toUser = transfer.toUserId();
        this.amountMinor = transfer.amountMinor();
        this.createdBy = createdBy;
        this.createdAt = createdAt;
        this.idempotencyKey = idempotencyKey;
        this.requestHash = requestHash;
    }

    void reverse(Instant when) {
        this.reversedAt = when;
    }

    public boolean isReversed() {
        return reversedAt != null;
    }

    public UUID getId() {
        return id;
    }

    public UUID getFromUser() {
        return fromUser;
    }

    public UUID getToUser() {
        return toUser;
    }

    public long getAmountMinor() {
        return amountMinor;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public String getRequestHash() {
        return requestHash;
    }
}
