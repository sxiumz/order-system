package ua.duikt.orders.app;

import ua.duikt.orders.concurrency.DispatchReport;
import ua.duikt.orders.concurrency.OrderDispatcher;
import ua.duikt.orders.model.Clothing;
import ua.duikt.orders.model.Electronics;
import ua.duikt.orders.model.Order;
import ua.duikt.orders.model.Product;
import ua.duikt.orders.processing.OrderProcessor;
import ua.duikt.orders.processing.ProductTypeMismatchException;
import ua.duikt.orders.storage.OrderRepository;
import ua.duikt.orders.storage.Storages;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class Main {

    public static void main(String[] args) throws Exception {
        OrderGenerator generator = new OrderGenerator();

        // 1. Генерація замовлень (JavaFaker + Lombok @Builder)
        List<Order<Electronics>> electronics = generator.electronicsOrders(5);
        List<Order<Clothing>> clothing = new ArrayList<>(generator.clothingOrders(5));
        clothing.add(generator.invalidClothingOrder());

        // Змішаний список: wildcard-тип з верхньою межею
        List<Order<? extends Product>> allOrders = new ArrayList<>();
        allOrders.addAll(electronics);
        allOrders.addAll(clothing);
        System.out.println("=== Згенеровано замовлень: " + allOrders.size() + " ===");
        allOrders.forEach(OrderProcessor::printOrder);              // посилання на статичний метод

        // 2. Фільтрація за типом товару лямбда-виразами
        Predicate<Order<? extends Product>> isElectronics = o -> o.getProduct() instanceof Electronics;
        long electronicsCount = allOrders.stream().filter(isElectronics).count();
        long clothingCount = allOrders.stream().filter(isElectronics.negate()).count();
        System.out.printf("%nФільтр: електроніка – %d, одяг – %d%n", electronicsCount, clothingCount);

        // 3. Узагальнені процесори та сховища (T extends Product)
        OrderRepository<Electronics> electronicsRepo = Storages.inMemory();
        OrderRepository<Clothing> clothingRepo = Storages.inMemory();
        OrderProcessor<Electronics> electronicsProcessor = new OrderProcessor<>(Electronics.class, electronicsRepo);
        OrderProcessor<Clothing> clothingProcessor = new OrderProcessor<>(Clothing.class, clothingRepo);

        // 4. Багатопотокова обробка
        System.out.println("\n=== Паралельна обробка (3 потоки) ===");
        try (OrderDispatcher dispatcher = new OrderDispatcher(3)) {
            DispatchReport e = dispatcher.dispatch(electronics, electronicsProcessor);
            DispatchReport c = dispatcher.dispatch(clothing, clothingProcessor);
            printReport("Електроніка", e);
            printReport("Одяг", c);
        }

        // 5. Результати зі сховищ: посилання на метод для виводу
        System.out.println("\n=== Збережені замовлення ===");
        electronicsRepo.findAll().forEach(OrderProcessor::printOrder);
        clothingRepo.findAll().forEach(OrderProcessor::printOrder);

        // 6. Агрегування: сума за категоріями (лямбди + Collectors)
        Map<String, BigDecimal> byCategory = List.of(electronicsRepo, clothingRepo).stream()
                .flatMap(repo -> repo.findAll().stream())
                .collect(Collectors.groupingBy(o -> o.getProduct().getCategory(),
                        Collectors.reducing(BigDecimal.ZERO, Order::getTotal, BigDecimal::add)));
        System.out.println("\nВиручка за категоріями: " + byCategory);
        System.out.println("Загальна виручка: " + totalOf(electronicsRepo.findAll()).add(totalOf(clothingRepo.findAll())) + " грн");
        System.out.println("Дорогі замовлення (> 10000 грн): "
                + electronicsRepo.findBy(o -> o.getTotal().compareTo(new BigDecimal("10000")) > 0).size());

        // 7. Виключення, пов'язане з узагальненнями
        System.out.println("\n=== Перевірка типу під час виконання ===");
        Order<? extends Product> wrongType = electronics.get(0);
        try {
            clothingProcessor.processAny(wrongType);
        } catch (ProductTypeMismatchException ex) {
            System.out.println("ProductTypeMismatchException: " + ex.getMessage());
        }

        // 8. Простий потік з лямбда-виразом (Runnable)
        Runnable orderTask = () -> System.out.println("Processing order in thread " + Thread.currentThread().getName());
        Thread thread = new Thread(orderTask, "single-order-thread");
        thread.start();
        thread.join();

        // 9. Контроль доступу модулів: внутрішній пакет storage.internal не експортовано
        System.out.println("\n=== Контроль доступу модулів ===");
        System.out.println("Клас сховища: " + electronicsRepo.getClass().getName()
                + " у модулі " + electronicsRepo.getClass().getModule().getName());
        try {
            electronicsRepo.getClass().getConstructor().newInstance();
        } catch (IllegalAccessException ex) {
            System.out.println("IllegalAccessException: " + ex.getMessage());
        }
    }

    /** Узагальнений метод з обмеженням: сума замовлень будь-якого підтипу Product. */
    static <T extends Product> BigDecimal totalOf(List<Order<T>> orders) {
        return orders.stream().map(Order::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static void printReport(String title, DispatchReport report) {
        System.out.printf("%s: оброблено %d, помилок %d, час %d мс%n",
                title, report.processed(), report.errors().size(), report.millis());
        report.errors().forEach(err -> System.out.println("  помилка: " + err));
    }
}
