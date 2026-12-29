
package com.financeme.api.repository;

import com.financeme.api.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TransactionRepository
        extends JpaRepository<Transaction, Long> {

    List<Transaction> findByUserId(Long userId);

    Optional<Transaction> findByIdAndUserId(Long id, Long userId);

    // Find transactions in chronological order
    List<Transaction> findByUserIdAndTypeOrderByTransactionDateAsc(
            Long userId,
            String type
    );

    @Query("""
        SELECT COALESCE(SUM(t.amount), 0)
        FROM Transaction t
        WHERE t.user.id = :userId
          AND t.type = 'EXPENSE'
          AND t.category = :category
          AND t.transactionDate >= :startDate
          AND t.transactionDate < :endDate
    """)
    BigDecimal getCategoryExpenseTotal(
            @Param("userId") Long userId,
            @Param("category") String category,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    @Query("""
        SELECT COALESCE(SUM(t.amount), 0)
        FROM Transaction t
        WHERE t.user.id = :userId
          AND t.type = 'INCOME'
          AND t.transactionDate >= :startDate
          AND t.transactionDate < :endDate
    """)
    BigDecimal getTotalIncome(
            @Param("userId") Long userId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    @Query("""
        SELECT COALESCE(SUM(t.amount), 0)
        FROM Transaction t
        WHERE t.user.id = :userId
          AND t.type = 'EXPENSE'
          AND t.transactionDate >= :startDate
          AND t.transactionDate < :endDate
    """)
    BigDecimal getTotalExpenses(
            @Param("userId") Long userId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    @Query(value = """
        SELECT
            DATE_FORMAT(transaction_date, '%Y-%m') AS month,
            COALESCE(SUM(
                CASE WHEN type = 'INCOME' THEN amount ELSE 0 END
            ), 0) AS income,
            COALESCE(SUM(
                CASE WHEN type = 'EXPENSE' THEN amount ELSE 0 END
            ), 0) AS expenses
        FROM transactions
        WHERE user_id = :userId
          AND transaction_date >= :startDate
          AND transaction_date < :endDate
        GROUP BY DATE_FORMAT(transaction_date, '%Y-%m')
        ORDER BY month
        """, nativeQuery = true)
    List<Object[]> getMonthlyAnalytics(
            @Param("userId") Long userId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    @Query("""
        SELECT t.category, SUM(t.amount)
        FROM Transaction t
        WHERE t.user.id = :userId
          AND t.type = 'EXPENSE'
          AND t.transactionDate >= :startDate
          AND t.transactionDate < :endDate
        GROUP BY t.category
    """)
    List<Object[]> getCategoryExpenses(
            @Param("userId") Long userId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    List<Transaction>
    findByUserIdAndTransactionDateGreaterThanEqualAndTransactionDateLessThanOrderByTransactionDateDesc(
            Long userId,
            LocalDate startDate,
            LocalDate endDate
    );
}
