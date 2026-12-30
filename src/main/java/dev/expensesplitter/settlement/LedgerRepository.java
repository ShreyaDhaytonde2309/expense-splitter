package dev.expensesplitter.settlement;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

public interface LedgerRepository extends Repository<Settlement, UUID> {

    @Query("""
            select new dev.expensesplitter.settlement.UserTotal(e.paidBy, sum(e.amountMinor))
            from Expense e where e.groupId = :groupId and e.deletedAt is null group by e.paidBy
            """)
    List<UserTotal> paid(UUID groupId);

    @Query("""
            select new dev.expensesplitter.settlement.UserTotal(key(s), sum(value(s)))
            from Expense e join e.shares s where e.groupId = :groupId and e.deletedAt is null group by key(s)
            """)
    List<UserTotal> owed(UUID groupId);

    @Query("""
            select new dev.expensesplitter.settlement.UserTotal(t.fromUser, sum(t.amountMinor))
            from Settlement t where t.groupId = :groupId and t.reversedAt is null group by t.fromUser
            """)
    List<UserTotal> sent(UUID groupId);

    @Query("""
            select new dev.expensesplitter.settlement.UserTotal(t.toUser, sum(t.amountMinor))
            from Settlement t where t.groupId = :groupId and t.reversedAt is null group by t.toUser
            """)
    List<UserTotal> received(UUID groupId);
}
