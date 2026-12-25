package io.github.krut369.stockflow.stock;

import io.github.krut369.stockflow.auth.CurrentUser;
import io.github.krut369.stockflow.common.PageResponse;
import io.github.krut369.stockflow.stock.StockDtos.MovementRequest;
import io.github.krut369.stockflow.stock.StockDtos.MovementResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products/{productId}/movements")
public class StockController {

    private final StockService stockService;

    public StockController(StockService stockService) {
        this.stockService = stockService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MovementResponse record(@PathVariable Long productId, @Valid @RequestBody MovementRequest request,
                                   @AuthenticationPrincipal CurrentUser user) {
        return stockService.record(productId, request, user.email());
    }

    @GetMapping
    public PageResponse<MovementResponse> history(@PathVariable Long productId,
                                                  @RequestParam(defaultValue = "0") int page,
                                                  @RequestParam(defaultValue = "20") int size) {
        return stockService.history(productId, PageRequest.of(Math.max(page, 0), Math.clamp(size, 1, 100)));
    }
}
