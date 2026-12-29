package uz.azamatkuanov.multi_tenant.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import uz.azamatkuanov.multi_tenant.model.entity.Sale;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public interface SaleRepository extends JpaRepository<Sale, Long> {

    @Query(value = """
        SELECT s FROM Sale s
        JOIN FETCH s.product
        JOIN FETCH s.seller
        WHERE s.company.id = :companyId
          AND s.deleted = false
          AND s.createdAt >= :from
          AND s.createdAt <= :to
        ORDER BY s.createdAt DESC
    """, countQuery = """
        SELECT COUNT(s) FROM Sale s
        WHERE s.company.id = :companyId
          AND s.deleted = false
          AND s.createdAt >= :from
          AND s.createdAt <= :to
    """)
    Page<Sale> findAllByCompanyAndDateRange(
            @Param("companyId") Long companyId,
            @Param("from") Instant from,
            @Param("to") Instant to,
            Pageable pageable
    );

    @Query("""
        SELECT s FROM Sale s
        JOIN FETCH s.product
        WHERE s.company.id = :companyId
          AND s.seller.id = :sellerId
          AND s.deleted = false
          AND s.createdAt >= :from
          AND s.createdAt <= :to
        ORDER BY s.createdAt DESC
    """)
    List<Sale> findAllBySellerAndDateRange(
            @Param("companyId") Long companyId,
            @Param("sellerId") Long sellerId,
            @Param("from") Instant from,
            @Param("to") Instant to
    );

    @Query("""
        SELECT s.paymentType, COALESCE(SUM(s.totalAmount), 0)
        FROM Sale s
        WHERE s.company.id = :companyId
          AND s.deleted = false
          AND s.createdAt >= :from
          AND s.createdAt <= :to
        GROUP BY s.paymentType
    """)
    List<Object[]> sumRevenueByPaymentType(
            @Param("companyId") Long companyId,
            @Param("from") Instant from,
            @Param("to") Instant to
    );

    @Query("""
        SELECT COALESCE(SUM((s.unitPrice - s.costPrice) * s.quantity), 0)
        FROM Sale s
        WHERE s.company.id = :companyId
          AND s.deleted = false
          AND s.createdAt >= :from
          AND s.createdAt <= :to
    """)
    BigDecimal calculateGrossProfit(
            @Param("companyId") Long companyId,
            @Param("from") Instant from,
            @Param("to") Instant to
    );

    @Query("""
    SELECT COALESCE(SUM(s.totalAmount), 0)
    FROM Sale s
    WHERE s.company.id = :companyId
      AND s.deleted = false
      AND s.createdAt >= :from
      AND s.createdAt < :to
""")
    BigDecimal sumRevenue(
            @Param("companyId") Long companyId,
            @Param("from") Instant from,
            @Param("to") Instant to
    );

    @Query("""
    SELECT COALESCE(SUM(s.costPrice * s.quantity), 0)
    FROM Sale s
    WHERE s.company.id = :companyId
      AND s.deleted = false
      AND s.createdAt >= :from
      AND s.createdAt < :to
""")
    BigDecimal sumCost(
            @Param("companyId") Long companyId,
            @Param("from") Instant from,
            @Param("to") Instant to
    );

    Page<Sale> findAllByCompanyIdOrderByCreatedAtDesc(Long companyId, Pageable pageable);
}