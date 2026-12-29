package uz.azamatkuanov.multi_tenant.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import uz.azamatkuanov.multi_tenant.model.dto.CreateSaleRequest;
import uz.azamatkuanov.multi_tenant.model.dto.sale.SaleResponse;
import uz.azamatkuanov.multi_tenant.model.entity.Sale;
import uz.azamatkuanov.multi_tenant.security.UserPrincipal;
import uz.azamatkuanov.multi_tenant.service.SaleService;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/sales")
@RequiredArgsConstructor
public class SaleController {

    private final SaleService saleService;

    @PostMapping
    @PreAuthorize("hasAnyRole('OWNER', 'SELLER')")
    public ResponseEntity<Sale> createSale(
            @Valid @RequestBody CreateSaleRequest request,
            @AuthenticationPrincipal UserPrincipal user
    ) {
        Sale sale = saleService.createSale(request, user.getCompanyId(), user.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(sale);
    }

    @GetMapping("/seller/{sellerId}")
    @PreAuthorize("hasAnyRole('OWNER', 'SUPER_ADMIN') or (hasRole('SELLER') and #sellerId == authentication.principal.id)")
    public ResponseEntity<List<Sale>> getSellerSales(
            @PathVariable Long sellerId,
            @AuthenticationPrincipal UserPrincipal user,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to
    ) {
        return ResponseEntity.ok(saleService.getSellerSales(user.getCompanyId(), sellerId, from, to));
    }

    @GetMapping
    public ResponseEntity<Page<SaleResponse>> getAll(
            @AuthenticationPrincipal UserPrincipal user,
            @PageableDefault(size = 15) Pageable pageable
    ) {
        return ResponseEntity.ok(saleService.getSales(user.getCompanyId(), pageable));
    }
}