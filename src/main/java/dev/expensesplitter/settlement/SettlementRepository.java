package dev.expensesplitter.settlement;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SettlementRepository extends JpaRepository<Settlement, UUID> {

    Optional<Settlement> findByCreatedByAndIdempotencyKey(UUID createdBy, String idempotencyKey);

    Page<Settlement> findByGroupIdAndReversedAtIsNullOrderByCreatedAtDesc(UUID groupId, Pageable pageable);

    Optional<Settlement> findByIdAndGroupIdAndReversedAtIsNull(UUID id, UUID groupId);
}
