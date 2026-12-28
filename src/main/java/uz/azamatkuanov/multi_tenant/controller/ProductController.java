package uz.azamatkuanov.multi_tenant.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import uz.azamatkuanov.multi_tenant.model.dto.PageResponse;
import uz.azamatkuanov.multi_tenant.model.dto.product.CreateProductRequest;
import uz.azamatkuanov.multi_tenant.model.dto.product.ProductOwnerResponse;
import uz.azamatkuanov.multi_tenant.model.dto.product.ProductSellerResponse;
import uz.azamatkuanov.multi_tenant.model.dto.product.RestockProductRequest;
import uz.azamatkuanov.multi_tenant.model.entity.Product;
import uz.azamatkuanov.multi_tenant.model.enums.Role;
import uz.azamatkuanov.multi_tenant.security.UserPrincipal;
import uz.azamatkuanov.multi_tenant.service.ProductService;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping
    @PreAuthorize("hasAnyRole('OWNER', 'SUPER_ADMIN')")
    public ResponseEntity<ProductOwnerResponse> createProduct(
            @Valid @RequestBody CreateProductRequest request,
            @AuthenticationPrincipal UserPrincipal user
    ) {
        Product product = productService.createProduct(request, user.getCompanyId());
        return ResponseEntity.status(HttpStatus.CREATED).body(ProductOwnerResponse.from(product));
    }

    @PatchMapping("/{productId}/restock")
    @PreAuthorize("hasAnyRole('OWNER', 'SUPER_ADMIN')")
    public ResponseEntity<ProductOwnerResponse> restock(
            @PathVariable Long productId,
            @Valid @RequestBody RestockProductRequest request,
            @AuthenticationPrincipal UserPrincipal user
    ) {
        Product updated = productService.restock(productId, request, user.getCompanyId());
        return ResponseEntity.ok(ProductOwnerResponse.from(updated));
    }

    @GetMapping
    public ResponseEntity<PageResponse<?>> searchProducts(
            @AuthenticationPrincipal UserPrincipal user,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String category,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        Page<Product> page = productService.searchProducts(user.getCompanyId(), search, category, pageable);

        if (user.getRole() == Role.OWNER || user.getRole() == Role.SUPER_ADMIN) {
            return ResponseEntity.ok(PageResponse.from(page.map(ProductOwnerResponse::from)));
        }
        return ResponseEntity.ok(PageResponse.from(page.map(ProductSellerResponse::from)));
    }

    @GetMapping("/low-stock")
    @PreAuthorize("hasAnyRole('OWNER', 'SUPER_ADMIN')")
    public ResponseEntity<List<ProductOwnerResponse>> getLowStock(
            @AuthenticationPrincipal UserPrincipal user,
            @RequestParam(defaultValue = "5") int threshold
    ) {
        List<ProductOwnerResponse> list = productService.getLowStockProducts(user.getCompanyId(), threshold)
                .stream()
                .map(ProductOwnerResponse::from)
                .toList();
        return ResponseEntity.ok(list);
    }

    @DeleteMapping("/{productId}")
    @PreAuthorize("hasAnyRole('OWNER', 'SUPER_ADMIN')")
    public ResponseEntity<Void> deleteProduct(
            @PathVariable Long productId,
            @AuthenticationPrincipal UserPrincipal user
    ) {
        productService.softDelete(productId, user.getCompanyId());
        return ResponseEntity.noContent().build();
    }
}