package uz.azamatkuanov.multi_tenant.model.dto.product;

import uz.azamatkuanov.multi_tenant.model.entity.Product;
import java.math.BigDecimal;

public record ProductSellerResponse(
        Long id,
        String name,
        String sku,
        String category,
        String size,
        String color,
        BigDecimal sellPrice,
        Integer quantity,
        String imageUrl
) {
    public static ProductSellerResponse from(Product p) {
        return new ProductSellerResponse(
                p.getId(), p.getName(), p.getSku(), p.getCategory(),
                p.getSize(), p.getColor(), p.getSellPrice(),
                p.getQuantity(), p.getImageUrl()
        );
    }
}