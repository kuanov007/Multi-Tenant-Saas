package uz.azamatkuanov.multi_tenant.model.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "products",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_product_company_sku", columnNames = {"company_id", "sku"})
    },
    indexes = {
        @Index(name = "idx_product_company_active", columnList = "company_id, is_deleted")
    }
)
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class Product extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(length = 50)
    private String sku;

    @Column(length = 50)
    private String category;

    @Column(length = 20)
    private String size;

    @Column(length = 30)
    private String color;

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @Column(name = "cost_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal costPrice;

    @Column(name = "sell_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal sellPrice;

    @Column(nullable = false)
    @Builder.Default
    private Integer quantity = 0;

    @Version
    private Long version;
}