package ru.yandex.praktikum.order;

import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import ru.yandex.praktikum.clients.OrderClient;
import ru.yandex.praktikum.models.Order;
import ru.yandex.praktikum.models.OrderColor;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import static org.hamcrest.Matchers.notNullValue;
import static ru.yandex.praktikum.config.Config.SC_CREATED_201;

@RunWith(Parameterized.class)
public class CreateOrderTest {
    private OrderClient orderClient;
    private final List<String> color;
    private final String description;
    private int orderTrack;

    public CreateOrderTest(List<String> color, String description) {
        this.color = color;
        this.description = description;
    }

    @Parameterized.Parameters(name = "Тест: {1}")
    public static Collection<Object[]> testData() {
        return Arrays.asList(new Object[][]{
                {List.of(OrderColor.BLACK.name()), "Только BLACK"},
                {List.of(OrderColor.GREY.name()), "Только GREY"},
                {Arrays.asList(OrderColor.BLACK.name(), OrderColor.GREY.name()), "Оба цвета"},
                {List.of(), "Без цвета"}
        });
    }

    @Before
    public void setUp() {
        orderClient = new OrderClient();
    }

    @After
    public void cleanUp() {
        if (orderTrack != 0) {
            try {
                // Пытаемся отменить заказ (если есть такая возможность)
                // orderClient.cancelOrder(orderTrack);
                System.out.println("Заказ с track " + orderTrack + " успешно создан");
            } catch (Exception e) {
                // Игнорируем ошибки при отмене
            }
        }
    }

    @Test
    @DisplayName("Создание заказа с разными цветами")
    @Description("Параметризованный тест создания заказа с различными вариантами цветов")
    public void createOrderWithDifferentColors() {
        Order order = new Order(
                "Naruto",
                "Uzumaki",
                "Konoha, 142 apt.",
                "4",
                "+7 800 355 35 35",
                5,
                "2024-06-06",
                "Saske, come back to Konoha",
                color
        );

        Response response = orderClient.create(order);

        response.then()
                .statusCode(SC_CREATED_201)
                .body("track", notNullValue());

        orderTrack = response.then().extract().path("track");
    }
}