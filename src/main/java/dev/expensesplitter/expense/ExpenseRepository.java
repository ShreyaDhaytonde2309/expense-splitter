package dev.expensesplitter.expense;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExpenseRepository extends JpaRepository<Expense, UUID> {

    Optional<Expense> findByCreatedByAndIdempotencyKey(UUID createdBy, String idempotencyKey);

    Optional<Expense> findByIdAndGroupIdAndDeletedAtIsNull(UUID id, UUID groupId);

    Page<Expense> findByGroupIdAndDeletedAtIsNullOrderByCreatedAtDesc(UUID groupId, Pageable pageable);
}
