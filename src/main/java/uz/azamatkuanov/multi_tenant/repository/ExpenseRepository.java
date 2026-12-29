package uz.azamatkuanov.multi_tenant.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import uz.azamatkuanov.multi_tenant.model.entity.Expense;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    @Query("""
                SELECT e FROM Expense e
                JOIN FETCH e.user
                WHERE e.company.id = :companyId
                  AND e.deleted = false
                  AND e.createdAt >= :from
                  AND e.createdAt <= :to
                ORDER BY e.createdAt DESC
            """)
    List<Expense> findAllByCompanyAndDateRange(
            @Param("companyId") Long companyId,
            @Param("from") Instant from,
            @Param("to") Instant to
    );

    @Query("""
                SELECT e FROM Expense e
                WHERE e.company.id = :companyId
                  AND e.user.id = :userId
                  AND e.deleted = false
                  AND e.createdAt >= :from
                  AND e.createdAt <= :to
                ORDER BY e.createdAt DESC
            """)
    List<Expense> findAllByUserAndDateRange(
            @Param("companyId") Long companyId,
            @Param("userId") Long userId,
            @Param("from") Instant from,
            @Param("to") Instant to
    );

    @Query("""
                SELECT e.paymentType, COALESCE(SUM(e.amount), 0)
                FROM Expense e
                WHERE e.company.id = :companyId
                  AND e.deleted = false
                  AND e.createdAt >= :from
                  AND e.createdAt <= :to
                GROUP BY e.paymentType
            """)
    List<Object[]> sumExpensesByPaymentType(
            @Param("companyId") Long companyId,
            @Param("from") Instant from,
            @Param("to") Instant to
    );

    @Query("""
                SELECT COALESCE(SUM(e.amount), 0)
                FROM Expense e
                WHERE e.company.id = :companyId
                  AND e.deleted = false
                  AND e.createdAt >= :from
                  AND e.createdAt < :to
            """)
    BigDecimal sumExpenses(
            @Param("companyId") Long companyId,
            @Param("from") Instant from,
            @Param("to") Instant to
    );

    Page<Expense> findAllByCompanyIdAndCreatedAtBetween(
            Long companyId,
            Instant from,
            Instant to,
            Pageable pageable
    );
}