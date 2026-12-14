package ua.duikt.orders.storage;

import ua.duikt.orders.model.Product;
import ua.duikt.orders.storage.internal.InMemoryOrderRepository;

/**
 * Єдина точка доступу до реалізацій сховища.
 * Інші модулі бачать лише інтерфейс OrderRepository.
 */
public final class Storages {

    private Storages() {
    }

    /** Потокобезпечне сховище в пам'яті. */
    public static <T extends Product> OrderRepository<T> inMemory() {
        return new InMemoryOrderRepository<>();
    }
}
