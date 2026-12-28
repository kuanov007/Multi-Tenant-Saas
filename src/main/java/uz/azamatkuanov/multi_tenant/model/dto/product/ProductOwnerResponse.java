package uz.azamatkuanov.multi_tenant.model.dto.product;

import uz.azamatkuanov.multi_tenant.model.entity.Product;
import java.math.BigDecimal;

public record ProductOwnerResponse(
        Long id,
        String name,
        String sku,
        String category,
        String size,
        String color,
        BigDecimal costPrice,
        BigDecimal sellPrice,
        Integer quantity,
        String imageUrl
) {
    public static ProductOwnerResponse from(Product p) {
        return new ProductOwnerResponse(
                p.getId(), p.getName(), p.getSku(), p.getCategory(),
                p.getSize(), p.getColor(), p.getCostPrice(),
                p.getSellPrice(), p.getQuantity(), p.getImageUrl()
        );
    }
}