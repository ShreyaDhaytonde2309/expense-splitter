package dev.expensesplitter.group;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface GroupRepository extends JpaRepository<ExpenseGroup, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select g from ExpenseGroup g where g.id = :id")
    Optional<ExpenseGroup> lockById(UUID id);

    @Query("""
            select g from ExpenseGroup g
            where g.id in (select m.groupId from GroupMember m where m.userId = :userId)
            order by g.createdAt desc
            """)
    Page<ExpenseGroup> findAllForUser(UUID userId, Pageable pageable);
}
