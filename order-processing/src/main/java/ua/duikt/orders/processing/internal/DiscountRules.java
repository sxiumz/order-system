package ua.duikt.orders.processing.internal;

import ua.duikt.orders.model.Clothing;
import ua.duikt.orders.model.Electronics;
import ua.duikt.orders.model.Product;

import java.math.BigDecimal;
import java.util.function.UnaryOperator;

/**
 * Внутрішні правила знижок. Пакет не експортується з модуля order.processing,
 * тому інші модулі не можуть ними скористатися напряму.
 */
public final class DiscountRules {

    private DiscountRules() {
    }

    public static <T extends Product> UnaryOperator<BigDecimal> forType(Class<T> type) {
        if (Electronics.class.isAssignableFrom(type)) {
            return DiscountRules::electronicsDiscount;   // посилання на статичний метод
        }
        if (Clothing.class.isAssignableFrom(type)) {
            return sum -> sum.multiply(new BigDecimal("0.90"));  // лямбда: -10% на одяг
        }
        return UnaryOperator.identity();
    }

    /** -5% на електроніку від 20 000 грн. */
    private static BigDecimal electronicsDiscount(BigDecimal sum) {
        return sum.compareTo(new BigDecimal("20000")) >= 0
                ? sum.multiply(new BigDecimal("0.95"))
                : sum;
    }
}
