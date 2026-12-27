package uz.azamatkuanov.multi_tenant.model.entity;

import jakarta.persistence.*;
import lombok.*;
import uz.azamatkuanov.multi_tenant.model.enums.PaymentType;

import java.math.BigDecimal;

@Entity
@Table(name = "expenses", indexes = {
    @Index(name = "idx_expense_company_created", columnList = "company_id, created_at"),
    @Index(name = "idx_expense_user_created", columnList = "user_id, created_at")
})
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class Expense extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_type", nullable = false, length = 20)
    private PaymentType paymentType;

    @Column(columnDefinition = "TEXT")
    private String note;
}