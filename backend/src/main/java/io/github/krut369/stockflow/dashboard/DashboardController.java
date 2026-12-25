package io.github.krut369.stockflow.dashboard;

import io.github.krut369.stockflow.product.ProductRepository;
import io.github.krut369.stockflow.stock.StockDtos.MovementResponse;
import io.github.krut369.stockflow.stock.StockMovementRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    public record DashboardResponse(long totalProducts, long totalUnits, BigDecimal inventoryValue,
                                    long lowStockCount, List<MovementResponse> recentMovements) {
    }

    private final ProductRepository products;
    private final StockMovementRepository movements;

    public DashboardController(ProductRepository products, StockMovementRepository movements) {
        this.products = products;
        this.movements = movements;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public DashboardResponse summary() {
        return new DashboardResponse(
                products.count(),
                products.totalUnits(),
                products.inventoryValue(),
                products.countLowStock(),
                movements.findTop10ByOrderByCreatedAtDescIdDesc().stream().map(MovementResponse::from).toList());
    }
}
