/**
 * Модуль зберігання замовлень.
 * Експортується лише API (пакет storage); реалізація в пакеті
 * storage.internal недоступна іншим модулям.
 */
module order.storage {
    requires transitive order.model;

    exports ua.duikt.orders.storage;
}
