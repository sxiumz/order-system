package ua.duikt.orders.model;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;
import lombok.With;

import java.math.BigDecimal;

/**
 * Узагальнене замовлення: T обмежений типом Product.
 * Order<String> чи Order<Object> не скомпілюються.
 */
@Getter
@Builder
@With
@ToString
public class Order<T extends Product> {
    private final long id;
    private final String customer;
    private final T product;
    private final int quantity;
    @Builder.Default
    private final OrderStatus status = OrderStatus.NEW;
    /** Підсумкова сума, обчислюється під час обробки. */
    private final BigDecimal total;

    /** Вартість без знижок. */
    public BigDecimal subtotal() {
        return product.getPrice().multiply(BigDecimal.valueOf(quantity));
    }
}
