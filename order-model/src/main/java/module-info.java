/**
 * Модуль моделі: товари та замовлення.
 * Lombok потрібен лише під час компіляції, тому requires static.
 */
module order.model {
    requires static lombok;

    exports ua.duikt.orders.model;
}
