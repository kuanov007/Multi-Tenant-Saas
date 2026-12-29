package uz.azamatkuanov.multi_tenant.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.azamatkuanov.multi_tenant.model.dto.CreateSaleRequest;
import uz.azamatkuanov.multi_tenant.model.dto.sale.SaleResponse;
import uz.azamatkuanov.multi_tenant.model.entity.Company;
import uz.azamatkuanov.multi_tenant.model.entity.Product;
import uz.azamatkuanov.multi_tenant.model.entity.Sale;
import uz.azamatkuanov.multi_tenant.model.entity.User;
import uz.azamatkuanov.multi_tenant.repository.ProductRepository;
import uz.azamatkuanov.multi_tenant.repository.SaleRepository;
import uz.azamatkuanov.multi_tenant.repository.UserRepository;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SaleService {

    private final SaleRepository saleRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    @Transactional
    public Sale createSale(CreateSaleRequest request, Long companyId, Long sellerId) {
        Product product = productRepository.findByIdAndCompanyIdAndDeletedFalse(request.productId(), companyId)
                .orElseThrow(() -> new IllegalArgumentException("Mahsulot topilmadi"));

        if (product.getQuantity() < request.quantity()) {
            throw new IllegalStateException(
                    "Omborda yetarli mahsulot yo'q. Qoldiq: " + product.getQuantity()
            );
        }

        User seller = userRepository.findByIdAndCompanyIdAndDeletedFalse(sellerId, companyId)
                .orElseThrow(() -> new IllegalArgumentException("Sotuvchi topilmadi"));

        product.setQuantity(product.getQuantity() - request.quantity());
        productRepository.save(product);

        BigDecimal finalUnitPrice = request.unitPrice() != null
                ? request.unitPrice()
                : product.getSellPrice();

        BigDecimal totalAmount = finalUnitPrice.multiply(BigDecimal.valueOf(request.quantity()));

        Company company = product.getCompany();

        Sale sale = Sale.builder()
                .company(company)
                .product(product)
                .seller(seller)
                .quantity(request.quantity())
                .unitPrice(finalUnitPrice)
                .costPrice(product.getCostPrice())
                .totalAmount(totalAmount)
                .paymentType(request.paymentType())
                .build();

        return saleRepository.save(sale);
    }

    @Transactional(readOnly = true)
    public List<Sale> getSellerSales(Long companyId, Long sellerId, Instant from, Instant to) {
        return saleRepository.findAllBySellerAndDateRange(companyId, sellerId, from, to);
    }

    @Transactional(readOnly = true)
    public Page<SaleResponse> getSales(Long companyId, Pageable pageable) {
        return saleRepository.findAllByCompanyIdOrderByCreatedAtDesc(companyId, pageable)
                .map(SaleResponse::from);
    }
}