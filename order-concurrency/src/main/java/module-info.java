/**
 * Модуль керування потоками: паралельна обробка замовлень.
 * Фабрика потоків у пакеті concurrency.internal не експортується.
 */
module order.concurrency {
    requires transitive order.processing;

    exports ua.duikt.orders.concurrency;
}
