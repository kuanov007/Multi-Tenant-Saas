package uz.azamatkuanov.multi_tenant.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import uz.azamatkuanov.multi_tenant.model.entity.Product;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findByIdAndCompanyIdAndDeletedFalse(Long id, Long companyId);

    @Query("""
        SELECT p FROM Product p
        WHERE p.company.id = :companyId
          AND p.deleted = false
          AND (:category IS NULL OR p.category = :category)
          AND (
               :search IS NULL
               OR LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(p.sku) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(p.size) LIKE LOWER(CONCAT('%', :search, '%'))
          )
        ORDER BY p.createdAt DESC
    """)
    Page<Product> searchProducts(
            @Param("companyId") Long companyId,
            @Param("search") String search,
            @Param("category") String category,
            Pageable pageable
    );

    List<Product> findAllByCompanyIdAndDeletedFalseAndQuantityLessThanEqualOrderByQuantityAsc(
            Long companyId,
            Integer threshold
    );

    boolean existsByCompanyIdAndSkuAndDeletedFalse(Long companyId, String sku);
}