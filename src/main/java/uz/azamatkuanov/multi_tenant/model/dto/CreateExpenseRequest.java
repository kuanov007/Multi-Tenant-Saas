package uz.azamatkuanov.multi_tenant.model.dto;

import jakarta.validation.constraints.*;
import uz.azamatkuanov.multi_tenant.model.enums.PaymentType;

import java.math.BigDecimal;

public record CreateExpenseRequest(
        @NotBlank(message = "Rasxod nomi kiritilishi shart")
        @Size(max = 150)
        String title,

        @NotNull(message = "Summa kiritilishi shart")
        @Positive(message = "Summa 0 dan katta bo'lishi kerak")
        BigDecimal amount,

        @NotNull(message = "To'lov turi tanlanishi shart")
        PaymentType paymentType,

        String note
) {}