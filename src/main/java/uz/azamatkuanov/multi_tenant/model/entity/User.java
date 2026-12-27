package uz.azamatkuanov.multi_tenant.model.entity;

import jakarta.persistence.*;
import lombok.*;
import uz.azamatkuanov.multi_tenant.model.enums.Role;

@Entity
@Table(name = "users", indexes = {
    @Index(name = "idx_user_company_role", columnList = "company_id, role"),
    @Index(name = "idx_user_username", columnList = "username", unique = true)
})
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class User extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id")
    private Company company;

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @Column(nullable = false, unique = true, length = 60)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(length = 20)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private boolean active = true;
}