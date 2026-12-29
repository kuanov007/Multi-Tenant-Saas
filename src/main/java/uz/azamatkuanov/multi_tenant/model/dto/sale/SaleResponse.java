package uz.azamatkuanov.multi_tenant.model.dto.sale;

import uz.azamatkuanov.multi_tenant.model.entity.Sale;
import uz.azamatkuanov.multi_tenant.model.enums.PaymentType;

import java.math.BigDecimal;
import java.time.Instant;

public record SaleResponse(
        Long id,
        String productName,
        String sellerName,
        Integer quantity,
        BigDecimal unitPrice,
        BigDecimal totalAmount,
        PaymentType paymentType,
        Instant createdAt
) {
    public static SaleResponse from(Sale sale) {
        return new SaleResponse(
                sale.getId(),
                sale.getProduct().getName(),
                sale.getSeller().getFullName(),
                sale.getQuantity(),
                sale.getUnitPrice(),
                sale.getTotalAmount(),
                sale.getPaymentType(),
                sale.getCreatedAt()
        );
    }
}
