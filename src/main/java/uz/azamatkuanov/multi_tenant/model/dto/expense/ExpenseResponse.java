package uz.azamatkuanov.multi_tenant.model.dto.expense;

import uz.azamatkuanov.multi_tenant.model.entity.Expense;
import uz.azamatkuanov.multi_tenant.model.enums.PaymentType;

import java.math.BigDecimal;
import java.time.Instant;

public record ExpenseResponse(
        Long id,
        String title,
        BigDecimal amount,
        PaymentType paymentType,
        String note,
        String createdBy,
        Instant createdAt
) {
    public static ExpenseResponse from(Expense expense) {
        return new ExpenseResponse(
                expense.getId(),
                expense.getTitle(),
                expense.getAmount(),
                expense.getPaymentType(),
                expense.getNote(),
                expense.getUser().getFullName(),
                expense.getCreatedAt()
        );
    }
}
