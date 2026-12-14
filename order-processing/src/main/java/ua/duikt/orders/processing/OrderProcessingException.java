package ua.duikt.orders.processing;

/** Помилка обробки замовлення (некоректні дані). */
public class OrderProcessingException extends RuntimeException {
    public OrderProcessingException(String message) {
        super(message);
    }
}
