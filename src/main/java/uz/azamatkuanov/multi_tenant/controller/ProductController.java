package uz.azamatkuanov.multi_tenant.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import uz.azamatkuanov.multi_tenant.model.dto.PageResponse;
import uz.azamatkuanov.multi_tenant.model.dto.product.CreateProductRequest;
import uz.azamatkuanov.multi_tenant.model.dto.product.ProductOwnerResponse;
import uz.azamatkuanov.multi_tenant.model.dto.product.ProductSellerResponse;
import uz.azamatkuanov.multi_tenant.model.dto.product.RestockProductRequest;
import uz.azamatkuanov.multi_tenant.model.entity.Product;
import uz.azamatkuanov.multi_tenant.model.enums.Role;
import uz.azamatkuanov.multi_tenant.service.ProductService;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping
    public ResponseEntity<ProductOwnerResponse> createProduct(
            @Valid @RequestBody CreateProductRequest request,
            @RequestHeader("X-Company-Id") Long companyId
    ) {
        Product product = productService.createProduct(request, companyId);
        return ResponseEntity.status(HttpStatus.CREATED).body(ProductOwnerResponse.from(product));
    }

    @PatchMapping("/{productId}/restock")
    public ResponseEntity<ProductOwnerResponse> restock(
            @PathVariable Long productId,
            @Valid @RequestBody RestockProductRequest request,
            @RequestHeader("X-Company-Id") Long companyId
    ) {
        Product updated = productService.restock(productId, request, companyId);
        return ResponseEntity.ok(ProductOwnerResponse.from(updated));
    }

    @GetMapping
    public ResponseEntity<PageResponse<?>> searchProducts(
            @RequestHeader("X-Company-Id") Long companyId,
            @RequestHeader(value = "X-User-Role", defaultValue = "SELLER") Role role,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String category,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        Page<Product> page = productService.searchProducts(companyId, search, category, pageable);

        if (role == Role.OWNER || role == Role.SUPER_ADMIN) {
            return ResponseEntity.ok(PageResponse.from(page.map(ProductOwnerResponse::from)));
        }
        return ResponseEntity.ok(PageResponse.from(page.map(ProductSellerResponse::from)));
    }

    @GetMapping("/low-stock")
    public ResponseEntity<List<ProductOwnerResponse>> getLowStock(
            @RequestHeader("X-Company-Id") Long companyId,
            @RequestParam(defaultValue = "5") int threshold
    ) {
        List<ProductOwnerResponse> list = productService.getLowStockProducts(companyId, threshold)
                .stream()
                .map(ProductOwnerResponse::from)
                .toList();
        return ResponseEntity.ok(list);
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<Void> deleteProduct(
            @PathVariable Long productId,
            @RequestHeader("X-Company-Id") Long companyId
    ) {
        productService.softDelete(productId, companyId);
        return ResponseEntity.noContent().build();
    }
}