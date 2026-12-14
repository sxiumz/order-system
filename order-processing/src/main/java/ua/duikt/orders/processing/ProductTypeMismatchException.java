package ua.duikt.orders.processing;

/**
 * Виключення, специфічне для узагальнень: через стирання типів (type erasure)
 * під час виконання процесор не знає свого T, тому перевіряє тип товару
 * явно через Class<T> і кидає це виключення замість ClassCastException.
 */
public class ProductTypeMismatchException extends OrderProcessingException {
    public ProductTypeMismatchException(Class<?> expected, Class<?> actual) {
        super("Процесор для " + expected.getSimpleName()
                + " отримав товар типу " + actual.getSimpleName());
    }
}
