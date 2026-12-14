package ua.duikt.orders.storage;

import ua.duikt.orders.model.Order;
import ua.duikt.orders.model.Product;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/** Сховище замовлень для товарів типу T (Product або підтип). */
public interface OrderRepository<T extends Product> {

    void save(Order<T> order);

    Optional<Order<T>> findById(long id);

    List<Order<T>> findAll();

    /** Пошук за довільною умовою (лямбда-вираз). */
    List<Order<T>> findBy(Predicate<? super Order<T>> condition);

    int count();
}
