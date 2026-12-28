package uz.azamatkuanov.multi_tenant.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.azamatkuanov.multi_tenant.model.dto.product.CreateProductRequest;
import uz.azamatkuanov.multi_tenant.model.dto.product.RestockProductRequest;
import uz.azamatkuanov.multi_tenant.model.entity.Company;
import uz.azamatkuanov.multi_tenant.model.entity.Product;
import uz.azamatkuanov.multi_tenant.repository.CompanyRepository;
import uz.azamatkuanov.multi_tenant.repository.ProductRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CompanyRepository companyRepository;

    @Transactional
    public Product createProduct(CreateProductRequest request, Long companyId) {
        Company company = companyRepository.findByIdAndDeletedFalse(companyId)
                .orElseThrow(() -> new IllegalArgumentException("Kompaniya topilmadi"));

        if (request.sku() != null && !request.sku().isBlank()
                && productRepository.existsByCompanyIdAndSkuAndDeletedFalse(companyId, request.sku().trim())) {
            throw new IllegalStateException("Bu SKU (" + request.sku() + ") ushbu do'konda allaqachon mavjud");
        }

        Product product = Product.builder()
                .company(company)
                .name(request.name().trim())
                .sku(request.sku() != null ? request.sku().trim() : null)
                .category(request.category())
                .size(request.size())
                .color(request.color())
                .costPrice(request.costPrice())
                .sellPrice(request.sellPrice())
                .quantity(request.quantity())
                .imageUrl(request.imageUrl())
                .build();

        return productRepository.save(product);
    }

    @Transactional
    public Product restock(Long productId, RestockProductRequest request, Long companyId) {
        Product product = productRepository.findByIdAndCompanyIdAndDeletedFalse(productId, companyId)
                .orElseThrow(() -> new IllegalArgumentException("Mahsulot topilmadi"));

        product.setQuantity(product.getQuantity() + request.addedQuantity());

        if (request.newCostPrice() != null) {
            product.setCostPrice(request.newCostPrice());
        }
        if (request.newSellPrice() != null) {
            product.setSellPrice(request.newSellPrice());
        }

        return productRepository.save(product);
    }

    @Transactional(readOnly = true)
    public Page<Product> searchProducts(Long companyId, String search, String category, Pageable pageable) {
        String cleanSearch = (search == null || search.isBlank()) ? null : search.trim();
        String cleanCategory = (category == null || category.isBlank()) ? null : category.trim();
        return productRepository.searchProducts(companyId, cleanSearch, cleanCategory, pageable);
    }

    @Transactional(readOnly = true)
    public List<Product> getLowStockProducts(Long companyId, int threshold) {
        return productRepository.findAllByCompanyIdAndDeletedFalseAndQuantityLessThanEqualOrderByQuantityAsc(
                companyId, threshold
        );
    }

    @Transactional
    public void softDelete(Long productId, Long companyId) {
        Product product = productRepository.findByIdAndCompanyIdAndDeletedFalse(productId, companyId)
                .orElseThrow(() -> new IllegalArgumentException("Mahsulot topilmadi"));
        product.setDeleted(true);
        productRepository.save(product);
    }
}