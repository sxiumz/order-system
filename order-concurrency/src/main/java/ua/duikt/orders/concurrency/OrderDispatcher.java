package ua.duikt.orders.concurrency;

import ua.duikt.orders.concurrency.internal.NamedThreadFactory;
import ua.duikt.orders.model.Order;
import ua.duikt.orders.model.Product;
import ua.duikt.orders.processing.OrderProcessor;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Розподіляє замовлення між потоками пулу. Кожне замовлення обробляється
 * окремим завданням (лямбда-вираз), помилки збираються без зупинки інших потоків.
 */
public class OrderDispatcher implements AutoCloseable {

    private final ExecutorService executor;

    public OrderDispatcher(int threads) {
        this.executor = Executors.newFixedThreadPool(threads, new NamedThreadFactory("order-worker"));
    }

    public <T extends Product> DispatchReport dispatch(List<Order<T>> orders, OrderProcessor<T> processor) {
        long start = System.nanoTime();
        AtomicInteger processed = new AtomicInteger();
        List<String> errors = new CopyOnWriteArrayList<>();

        List<CompletableFuture<Void>> futures = orders.stream()
                .map(order -> CompletableFuture
                        .supplyAsync(() -> processor.process(order), executor)   // лямбда-завдання для потоку
                        .thenAccept(result -> processed.incrementAndGet())
                        .exceptionally(ex -> {
                            errors.add(ex.getCause() != null ? ex.getCause().getMessage() : ex.getMessage());
                            return null;
                        }))
                .toList();

        CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new)).join();
        long millis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
        return new DispatchReport(processed.get(), Collections.unmodifiableList(errors), millis);
    }

    @Override
    public void close() {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
