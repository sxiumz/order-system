package ua.duikt.orders.model;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

import java.math.BigDecimal;

/** Електроніка. Об'єкти створюються через Lombok @Builder. */
@Getter
@ToString(callSuper = true)
public class Electronics extends Product {
    private final String brand;
    private final int warrantyMonths;

    @Builder
    private Electronics(String id, String name, BigDecimal price, String brand, int warrantyMonths) {
        super(id, name, price);
        this.brand = brand;
        this.warrantyMonths = warrantyMonths;
    }

    @Override
    public String getCategory() {
        return "Електроніка";
    }
}
