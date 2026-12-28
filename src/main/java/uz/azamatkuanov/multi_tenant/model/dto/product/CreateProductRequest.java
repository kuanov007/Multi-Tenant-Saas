package uz.azamatkuanov.multi_tenant.model.dto.product;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record CreateProductRequest(
        @NotBlank(message = "Mahsulot nomi kiritilishi shart")
        @Size(max = 200)
        String name,

        @Size(max = 100)
        String sku,

        @Size(max = 100)
        String category,

        @Size(max = 50)
        String size,

        @Size(max = 50)
        String color,

        @NotNull(message = "Kelish narxi kiritilishi shart")
        @PositiveOrZero(message = "Narx manfiy bo'lmasligi kerak")
        BigDecimal costPrice,

        @NotNull(message = "Sotish narxi kiritilishi shart")
        @Positive(message = "Sotish narxi 0 dan katta bo'lishi kerak")
        BigDecimal sellPrice,

        @NotNull(message = "Boshlang'ich miqdor kiritilishi shart")
        @PositiveOrZero(message = "Miqdor manfiy bo'lmasligi kerak")
        Integer quantity,

        @Size(max = 500)
        String imageUrl
) {}