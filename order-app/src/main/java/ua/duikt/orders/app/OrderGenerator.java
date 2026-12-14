package ua.duikt.orders.app;

import com.github.javafaker.Faker;
import ua.duikt.orders.model.Clothing;
import ua.duikt.orders.model.Electronics;
import ua.duikt.orders.model.Order;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.IntStream;

/** Генерує тестові товари і замовлення за допомогою JavaFaker та Lombok @Builder. */
public class OrderGenerator {

    private final Faker faker = new Faker(Locale.forLanguageTag("uk"));
    private final AtomicLong ids = new AtomicLong(1);

    public Electronics randomElectronics() {
        return Electronics.builder()
                .id(faker.code().ean8())
                .name(faker.options().option("Ноутбук", "Смартфон", "Навушники", "Монітор", "Планшет")
                        + " " + faker.options().option("Lenovo", "Samsung", "Apple", "Xiaomi", "Sony"))
                .brand(faker.company().name())
                .price(BigDecimal.valueOf(faker.number().numberBetween(1500, 45000)))
                .warrantyMonths(faker.options().option(12, 24, 36))
                .build();
    }

    public Clothing randomClothing() {
        return Clothing.builder()
                .id(faker.code().ean8())
                .name(faker.options().option("Куртка", "Худі", "Джинси", "Сукня", "Футболка")
                        + " " + faker.color().name())
                .size(faker.options().option("S", "M", "L", "XL"))
                .material(faker.options().option("бавовна", "льон", "шерсть", "денім", "поліестер"))
                .price(BigDecimal.valueOf(faker.number().numberBetween(300, 4000)))
                .build();
    }

    public List<Order<Electronics>> electronicsOrders(int count) {
        return IntStream.range(0, count)
                .mapToObj(i -> Order.<Electronics>builder()
                        .id(ids.getAndIncrement())
                        .customer(faker.name().fullName())
                        .product(randomElectronics())
                        .quantity(faker.number().numberBetween(1, 3))
                        .build())
                .toList();
    }

    public List<Order<Clothing>> clothingOrders(int count) {
        return IntStream.range(0, count)
                .mapToObj(i -> Order.<Clothing>builder()
                        .id(ids.getAndIncrement())
                        .customer(faker.name().fullName())
                        .product(randomClothing())
                        .quantity(faker.number().numberBetween(1, 4))
                        .build())
                .toList();
    }

    /** Некоректне замовлення (кількість 0) для перевірки обробки виключень. */
    public Order<Clothing> invalidClothingOrder() {
        return Order.<Clothing>builder()
                .id(ids.getAndIncrement())
                .customer(faker.name().fullName())
                .product(randomClothing())
                .quantity(0)
                .build();
    }
}
