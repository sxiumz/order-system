package ua.duikt.orders.processing;

import ua.duikt.orders.model.Order;
import ua.duikt.orders.model.OrderStatus;
import ua.duikt.orders.model.Product;
import ua.duikt.orders.processing.internal.DiscountRules;
import ua.duikt.orders.storage.OrderRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.function.UnaryOperator;

/**
 * Узагальнений обробник замовлень. T обмежений типом Product,
 * тому працює лише з електронікою, одягом та іншими підтипами Product.
 */
public class OrderProcessor<T extends Product> {

    private final Class<T> productType;
    private final OrderRepository<T> repository;
    /** Правило знижки, передається як лямбда або посилання на метод. */
    private final UnaryOperator<BigDecimal> discount;

    public OrderProcessor(Class<T> productType, OrderRepository<T> repository) {
        this(productType, repository, DiscountRules.forType(productType));
    }

    public OrderProcessor(Class<T> productType, OrderRepository<T> repository,
                          UnaryOperator<BigDecimal> discount) {
        this.productType = productType;
        this.repository = repository;
        this.discount = discount;
    }

    /** Обробка замовлення: перевірка, розрахунок суми, збереження. */
    public Order<T> process(Order<T> order) {
        validate(order);
        BigDecimal total = discount.apply(order.subtotal()).setScale(2, RoundingMode.HALF_UP);
        Order<T> processed = order.withTotal(total).withStatus(OrderStatus.PROCESSED);
        repository.save(processed);
        log(processed);
        return processed;
    }

    /**
     * Обробка замовлення невідомого типу (Order<? extends Product>).
     * Перевіряє тип товару під час виконання і безпечно приводить його до T.
     */
    @SuppressWarnings("unchecked")
    public Order<T> processAny(Order<? extends Product> order) {
        Product product = order.getProduct();
        if (!productType.isInstance(product)) {
            throw new ProductTypeMismatchException(productType, product.getClass());
        }
        return process((Order<T>) order);
    }

    public Class<T> getProductType() {
        return productType;
    }

    public OrderRepository<T> getRepository() {
        return repository;
    }

    /** Статичний метод для використання як посилання на метод: OrderProcessor::printOrder. */
    public static void printOrder(Order<? extends Product> order) {
        System.out.printf("  #%-3d %-12s %-32s x%d = %s грн [%s]%n",
                order.getId(), order.getProduct().getCategory(), order.getProduct().getName(),
                order.getQuantity(), order.getTotal() != null ? order.getTotal() : order.subtotal(),
                order.getStatus());
    }

    private void validate(Order<T> order) {
        if (order.getQuantity() <= 0) {
            throw new OrderProcessingException("Замовлення #" + order.getId()
                    + ": кількість має бути більшою за 0, отримано " + order.getQuantity());
        }
        if (order.getCustomer() == null || order.getCustomer().isBlank()) {
            throw new OrderProcessingException("Замовлення #" + order.getId() + ": не вказано покупця");
        }
    }

    private void log(Order<T> order) {
        System.out.printf("[%s] оброблено #%d %s (%s) -> %s грн%n",
                Thread.currentThread().getName(), order.getId(),
                order.getProduct().getName(), order.getProduct().getCategory(), order.getTotal());
    }
}
