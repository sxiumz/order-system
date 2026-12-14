/**
 * Модуль обробки замовлень.
 * Пакет processing.internal (правила знижок) не експортується.
 */
module order.processing {
    requires transitive order.model;
    requires transitive order.storage;

    exports ua.duikt.orders.processing;
}
