package io.github.krut369.stockflow.product;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;

public final class ProductDtos {

    private ProductDtos() {
    }

    public record ProductRequest(
            @NotBlank @Size(max = 40)
            @Pattern(regexp = "[A-Za-z0-9-]+", message = "may only contain letters, numbers and dashes")
            String sku,
            @NotBlank @Size(max = 160) String name,
            @Size(max = 1000) String description,
            Long categoryId,
            @NotNull @DecimalMin("0.00") @Digits(integer = 10, fraction = 2) BigDecimal unitPrice,
            @Min(0) int initialQuantity,
            @Min(0) int reorderLevel) {
    }

    public record ProductResponse(Long id, String sku, String name, String description, Long categoryId,
                                  String categoryName, BigDecimal unitPrice, int quantity, int reorderLevel,
                                  boolean lowStock, Instant updatedAt) {

        public static ProductResponse from(Product p) {
            var category = p.getCategory();
            return new ProductResponse(p.getId(), p.getSku(), p.getName(), p.getDescription(),
                    category == null ? null : category.getId(), category == null ? null : category.getName(),
                    p.getUnitPrice(), p.getQuantity(), p.getReorderLevel(), p.isLowStock(), p.getUpdatedAt());
        }
    }
}
