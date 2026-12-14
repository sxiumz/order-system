package ua.duikt.orders.concurrency;

import java.util.List;

/** Результат паралельної обробки. */
public record DispatchReport(int processed, List<String> errors, long millis) {
}
