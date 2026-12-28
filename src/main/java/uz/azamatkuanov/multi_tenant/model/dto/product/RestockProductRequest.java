package uz.azamatkuanov.multi_tenant.model.dto.product;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;

public record RestockProductRequest(
        @NotNull(message = "Qo'shilayotgan miqdor kiritilishi shart")
        @Positive(message = "Miqdor 0 dan katta bo'lishi kerak")
        Integer addedQuantity,

        @PositiveOrZero
        BigDecimal newCostPrice,

        @Positive
        BigDecimal newSellPrice
) {}