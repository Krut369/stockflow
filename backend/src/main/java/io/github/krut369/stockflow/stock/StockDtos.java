package io.github.krut369.stockflow.stock;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;

public final class StockDtos {

    private StockDtos() {
    }

    public record MovementRequest(
            @NotNull MovementType type,
            @Min(value = 1, message = "must be at least 1") @Max(1_000_000) int quantity,
            @Size(max = 255) String note) {
    }

    public record MovementResponse(Long id, Long productId, String productSku, String productName,
                                   MovementType type, int quantity, int resultingQuantity, String note,
                                   String performedBy, Instant createdAt) {

        public static MovementResponse from(StockMovement m) {
            var p = m.getProduct();
            return new MovementResponse(m.getId(), p.getId(), p.getSku(), p.getName(), m.getType(),
                    m.getQuantity(), m.getResultingQuantity(), m.getNote(), m.getPerformedBy(), m.getCreatedAt());
        }
    }
}
