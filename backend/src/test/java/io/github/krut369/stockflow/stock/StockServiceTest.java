package io.github.krut369.stockflow.stock;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.github.krut369.stockflow.common.ConflictException;
import io.github.krut369.stockflow.common.NotFoundException;
import io.github.krut369.stockflow.product.Product;
import io.github.krut369.stockflow.product.ProductRepository;
import io.github.krut369.stockflow.stock.StockDtos.MovementRequest;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StockServiceTest {

    @Mock
    ProductRepository products;

    @Mock
    StockMovementRepository movements;

    @InjectMocks
    StockService service;

    private Product product(int quantity) {
        return new Product("EL-1", "Mouse", null, null, new BigDecimal("10.00"), quantity, 2);
    }

    @Test
    void stockInIncreasesQuantityAndRecordsTheResult() {
        Product product = product(5);
        when(products.findForUpdate(1L)).thenReturn(Optional.of(product));
        when(movements.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var result = service.record(1L, new MovementRequest(MovementType.IN, 3, " delivery "), "sam@x.dev");

        assertThat(product.getQuantity()).isEqualTo(8);
        assertThat(result.resultingQuantity()).isEqualTo(8);
        assertThat(result.note()).isEqualTo("delivery");
        assertThat(result.performedBy()).isEqualTo("sam@x.dev");
    }

    @Test
    void stockOutCannotTakeMoreThanIsAvailable() {
        Product product = product(2);
        when(products.findForUpdate(1L)).thenReturn(Optional.of(product));

        assertThatThrownBy(() -> service.record(1L, new MovementRequest(MovementType.OUT, 3, null), "sam@x.dev"))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("Only 2 units");
        assertThat(product.getQuantity()).isEqualTo(2);
        verify(movements, never()).save(any());
    }

    @Test
    void stockOutCanEmptyTheShelf() {
        Product product = product(2);
        when(products.findForUpdate(1L)).thenReturn(Optional.of(product));
        when(movements.save(any())).thenAnswer(inv -> inv.getArgument(0));

        service.record(1L, new MovementRequest(MovementType.OUT, 2, null), "sam@x.dev");

        assertThat(product.getQuantity()).isZero();
        assertThat(product.isLowStock()).isTrue();
    }

    @Test
    void unknownProductIsNotFound() {
        when(products.findForUpdate(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.record(9L, new MovementRequest(MovementType.IN, 1, null), "sam@x.dev"))
                .isInstanceOf(NotFoundException.class);
    }
}
