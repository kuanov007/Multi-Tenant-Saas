package uz.azamatkuanov.multi_tenant.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import uz.azamatkuanov.multi_tenant.model.dto.CreateSaleRequest;
import uz.azamatkuanov.multi_tenant.model.entity.Sale;
import uz.azamatkuanov.multi_tenant.service.SaleService;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/sales")
@RequiredArgsConstructor
public class SaleController {

    private final SaleService saleService;

    @PostMapping
    public ResponseEntity<Sale> createSale(
            @Valid @RequestBody CreateSaleRequest request,
            @RequestHeader("X-Company-Id") Long companyId,
            @RequestHeader("X-User-Id") Long sellerId
    ) {
        Sale sale = saleService.createSale(request, companyId, sellerId);
        return ResponseEntity.status(HttpStatus.CREATED).body(sale);
    }

    @GetMapping("/seller/{sellerId}")
    public ResponseEntity<List<Sale>> getSellerSales(
            @PathVariable Long sellerId,
            @RequestHeader("X-Company-Id") Long companyId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to
    ) {
        return ResponseEntity.ok(saleService.getSellerSales(companyId, sellerId, from, to));
    }
}