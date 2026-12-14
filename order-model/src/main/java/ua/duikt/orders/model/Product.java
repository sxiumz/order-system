package ua.duikt.orders.model;

import lombok.Getter;
import lombok.ToString;

import java.math.BigDecimal;

/** Базовий клас товару. Система обробляє лише Product та його підтипи. */
@Getter
@ToString
public abstract class Product {
    private final String id;
    private final String name;
    private final BigDecimal price;

    protected Product(String id, String name, BigDecimal price) {
        if (price == null || price.signum() < 0) {
            throw new IllegalArgumentException("Ціна товару не може бути від'ємною: " + price);
        }
        this.id = id;
        this.name = name;
        this.price = price;
    }

    /** Категорія товару для звітів і фільтрації. */
    public abstract String getCategory();
}
