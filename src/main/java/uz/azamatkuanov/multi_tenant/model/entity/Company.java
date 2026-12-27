package uz.azamatkuanov.multi_tenant.model.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "companies", indexes = {
    @Index(name = "idx_company_slug", columnList = "slug", unique = true)
})
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class Company extends BaseEntity {

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, unique = true, length = 100)
    private String slug;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private boolean active = true;
}