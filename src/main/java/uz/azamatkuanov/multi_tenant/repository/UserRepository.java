package uz.azamatkuanov.multi_tenant.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import uz.azamatkuanov.multi_tenant.model.entity.User;
import uz.azamatkuanov.multi_tenant.model.enums.Role;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    @EntityGraph(attributePaths = "company")
    Page<User> findAllByDeletedFalse(Pageable pageable);

    Optional<User> findByIdAndDeletedFalse(Long id);

    Optional<User> findByUsernameAndDeletedFalse(String username);

    Optional<User> findByIdAndCompanyIdAndDeletedFalse(Long id, Long companyId);

    List<User> findAllByCompanyIdAndRoleAndDeletedFalseOrderByCreatedAtDesc(Long companyId, Role role);

    boolean existsByUsername(String username);

    List<User> findAllByCompanyIdAndDeletedFalse(Long companyId);

}