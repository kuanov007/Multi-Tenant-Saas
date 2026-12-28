package uz.azamatkuanov.multi_tenant.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uz.azamatkuanov.multi_tenant.model.entity.Company;

import java.util.List;
import java.util.Optional;

public interface CompanyRepository extends JpaRepository<Company, Long> {

    Optional<Company> findBySlugAndDeletedFalse(String slug);

    Optional<Company> findByIdAndDeletedFalse(Long id);

    List<Company> findAllByDeletedFalseOrderByCreatedAtDesc();

    boolean existsBySlug(String slug);
}