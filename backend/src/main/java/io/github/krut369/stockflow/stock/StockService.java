package io.github.krut369.stockflow.stock;

import io.github.krut369.stockflow.common.ConflictException;
import io.github.krut369.stockflow.common.NotFoundException;
import io.github.krut369.stockflow.common.PageResponse;
import io.github.krut369.stockflow.product.Product;
import io.github.krut369.stockflow.product.ProductRepository;
import io.github.krut369.stockflow.stock.StockDtos.MovementRequest;
import io.github.krut369.stockflow.stock.StockDtos.MovementResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class StockService {

    private final ProductRepository products;
    private final StockMovementRepository movements;

    public StockService(ProductRepository products, StockMovementRepository movements) {
        this.products = products;
        this.movements = movements;
    }

    /** Records a stock movement and updates the product's quantity in one transaction. */
    @Transactional
    public MovementResponse record(Long productId, MovementRequest request, String performedBy) {
        Product product = products.findForUpdate(productId)
                .orElseThrow(() -> new NotFoundException("Product", productId));

        int delta = request.type() == MovementType.IN ? request.quantity() : -request.quantity();
        if (product.getQuantity() + delta < 0) {
            throw new ConflictException("Only " + product.getQuantity() + " units of " + product.getSku()
                    + " are in stock");
        }
        product.adjustQuantity(delta);

        String note = StringUtils.hasText(request.note()) ? request.note().trim() : null;
        StockMovement movement = movements.save(new StockMovement(product, request.type(), request.quantity(),
                product.getQuantity(), note, performedBy));
        return MovementResponse.from(movement);
    }

    @Transactional(readOnly = true)
    public PageResponse<MovementResponse> history(Long productId, Pageable pageable) {
        if (!products.existsById(productId)) {
            throw new NotFoundException("Product", productId);
        }
        return PageResponse.from(movements.findByProductIdOrderByCreatedAtDescIdDesc(productId, pageable)
                .map(MovementResponse::from));
    }
}
