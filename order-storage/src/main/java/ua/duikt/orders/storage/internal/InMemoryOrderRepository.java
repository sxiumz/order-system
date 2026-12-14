package ua.duikt.orders.storage.internal;

import ua.duikt.orders.model.Order;
import ua.duikt.orders.model.Product;
import ua.duikt.orders.storage.OrderRepository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

/**
 * Внутрішня реалізація сховища на ConcurrentHashMap.
 * Пакет не експортується, тому клас не можна використати з інших модулів
 * навіть через рефлексію.
 */
public class InMemoryOrderRepository<T extends Product> implements OrderRepository<T> {

    private final Map<Long, Order<T>> orders = new ConcurrentHashMap<>();

    @Override
    public void save(Order<T> order) {
        orders.put(order.getId(), order);
    }

    @Override
    public Optional<Order<T>> findById(long id) {
        return Optional.ofNullable(orders.get(id));
    }

    @Override
    public List<Order<T>> findAll() {
        return orders.values().stream()
                .sorted(Comparator.comparingLong(Order::getId))
                .toList();
    }

    @Override
    public List<Order<T>> findBy(Predicate<? super Order<T>> condition) {
        return findAll().stream().filter(condition).toList();
    }

    @Override
    public int count() {
        return orders.size();
    }
}
