package ru.yandex.praktikum.order;

import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import ru.yandex.praktikum.clients.OrderClient;
import ru.yandex.praktikum.config.AllureListener;
import ru.yandex.praktikum.models.Order;

import java.util.List;

import static org.hamcrest.Matchers.notNullValue;
import static ru.yandex.praktikum.config.Config.*;

@RunWith(AllureListener.class)
public class GetOrderTest {
    private OrderClient orderClient;
    private int orderTrack;

    @Before
    public void setUp() {
        orderClient = new OrderClient();

        Order order = new Order(
                "Naruto",
                "Uzumaki",
                "Konoha, 142 apt.",
                "4",
                "+7 800 355 35 35",
                5,
                "2024-06-06",
                "Saske, come back to Konoha",
                List.of("BLACK")
        );
        Response createResponse = orderClient.create(order);
        createResponse.then().statusCode(SC_CREATED_201);
        orderTrack = createResponse.then().extract().path("track");
    }

    @Test
    @DisplayName("Получение заказа по номеру")
    @Description("Проверка успешного получения заказа по его номеру")
    public void getOrderByTrackSuccess() {
        Response response = orderClient.getOrderByTrack(orderTrack);

        response.then()
                .statusCode(SC_OK_200)
                .body("order", notNullValue());
    }

    @Test
    @DisplayName("Получение заказа без номера")
    @Description("Проверка получения заказа без указания номера")
    public void getOrderWithoutTrackError() {
        Response response = orderClient.getOrderByTrack(0);

        response.then()
                .statusCode(SC_NOT_FOUND_404);
    }

    @Test
    @DisplayName("Получение несуществующего заказа")
    @Description("Проверка получения заказа с несуществующим номером")
    public void getNonExistentOrderError() {
        Response response = orderClient.getOrderByTrack(999999);

        response.then()
                .statusCode(SC_NOT_FOUND_404);
    }
}