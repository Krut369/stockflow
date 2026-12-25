package io.github.krut369.stockflow.product;

import io.github.krut369.stockflow.category.Category;
import io.github.krut369.stockflow.category.CategoryRepository;
import io.github.krut369.stockflow.common.ConflictException;
import io.github.krut369.stockflow.common.NotFoundException;
import io.github.krut369.stockflow.common.PageResponse;
import io.github.krut369.stockflow.product.ProductDtos.ProductRequest;
import io.github.krut369.stockflow.product.ProductDtos.ProductResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class ProductService {

    private final ProductRepository products;
    private final CategoryRepository categories;

    public ProductService(ProductRepository products, CategoryRepository categories) {
        this.products = products;
        this.categories = categories;
    }

    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> search(String search, Long categoryId, boolean lowStock, Pageable pageable) {
        String term = StringUtils.hasText(search) ? search.trim() : null;
        return PageResponse.from(products.search(term, categoryId, lowStock, pageable).map(ProductResponse::from));
    }

    @Transactional(readOnly = true)
    public ProductResponse get(Long id) {
        return ProductResponse.from(find(id));
    }

    @Transactional
    public ProductResponse create(ProductRequest request) {
        String sku = normaliseSku(request.sku());
        if (products.existsBySkuIgnoreCase(sku)) {
            throw new ConflictException("SKU " + sku + " is already in use");
        }
        Product product = new Product(sku, request.name().trim(), request.description(),
                category(request.categoryId()), request.unitPrice(), request.initialQuantity(),
                request.reorderLevel());
        return ProductResponse.from(products.save(product));
    }

    /** Updates the catalogue details. Quantity only changes through stock movements, so it is ignored here. */
    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        Product product = find(id);
        String sku = normaliseSku(request.sku());
        products.findBySkuIgnoreCase(sku)
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> {
                    throw new ConflictException("SKU " + sku + " is already in use");
                });
        product.updateDetails(sku, request.name().trim(), request.description(), category(request.categoryId()),
                request.unitPrice(), request.reorderLevel());
        return ProductResponse.from(product);
    }

    @Transactional
    public void delete(Long id) {
        products.delete(find(id));
    }

    Product find(Long id) {
        return products.findById(id).orElseThrow(() -> new NotFoundException("Product", id));
    }

    private Category category(Long categoryId) {
        if (categoryId == null) {
            return null;
        }
        return categories.findById(categoryId).orElseThrow(() -> new NotFoundException("Category", categoryId));
    }

    private static String normaliseSku(String sku) {
        return sku.trim().toUpperCase();
    }
}
