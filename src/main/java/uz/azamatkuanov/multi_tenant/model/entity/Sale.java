package uz.azamatkuanov.multi_tenant.model.entity;

import jakarta.persistence.*;
import lombok.*;
import uz.azamatkuanov.multi_tenant.model.enums.PaymentType;

import java.math.BigDecimal;

@Entity
@Table(name = "sales", indexes = {
    @Index(name = "idx_sale_company_created", columnList = "company_id, created_at"),
    @Index(name = "idx_sale_seller_created", columnList = "seller_id, created_at")
})
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class Sale extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "seller_id", nullable = false)
    private User seller;

    @Column(nullable = false)
    private Integer quantity;

    @Column(name = "unit_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice; // Sotilgan narxi (chegirma bo'lishi mumkin)

    @Column(name = "cost_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal costPrice; // Snapshot: o'sha paytdagi kelish narxi

    @Column(name = "total_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount; // unitPrice * quantity

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_type", nullable = false, length = 20)
    private PaymentType paymentType;
}