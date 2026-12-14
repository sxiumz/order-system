/**
 * Головний модуль застосунку: генерує замовлення та запускає обробку.
 * order.concurrency транзитивно надає order.processing, order.storage та order.model.
 */
module order.app {
    requires order.concurrency;
    requires javafaker;          // автоматичний модуль (JavaFaker без module-info)
}
