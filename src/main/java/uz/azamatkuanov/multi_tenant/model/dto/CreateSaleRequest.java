package uz.azamatkuanov.multi_tenant.model.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import uz.azamatkuanov.multi_tenant.model.enums.PaymentType;

public record CreateSaleRequest(
        @NotNull(message = "Mahsulot ID si kiritilishi shart")
        Long productId,

        @NotNull(message = "Miqdor kiritilishi shart")
        @Positive(message = "Miqdor 0 dan katta bo'lishi kerak")
        Integer quantity,

        @Positive(message = "Narx 0 dan katta bo'lishi kerak")
        BigDecimal unitPrice,

        @NotNull(message = "To'lov turi tanlanishi shart")
        PaymentType paymentType
) {}