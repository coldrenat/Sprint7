package ru.yandex.praktikum.order;

import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import ru.yandex.praktikum.clients.CourierClient;
import ru.yandex.praktikum.clients.OrderClient;
import ru.yandex.praktikum.config.AllureListener;
import ru.yandex.praktikum.models.Courier;
import ru.yandex.praktikum.models.CourierCredentials;
import ru.yandex.praktikum.models.Order;

import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.hamcrest.Matchers.equalTo;
import static ru.yandex.praktikum.config.Config.*;

@RunWith(AllureListener.class)
public class AcceptOrderTest {
    private OrderClient orderClient;
    private CourierClient courierClient;
    private int orderTrack;
    private int orderId;
    private int courierId;
    private Courier courier;

    @Before
    public void setUp() {
        orderClient = new OrderClient();
        courierClient = new CourierClient();

        courier = new Courier("ninja" + System.currentTimeMillis(), "1234", "saske");
        Response createCourierResponse = courierClient.create(courier);
        createCourierResponse.then().statusCode(SC_CREATED_201);

        Response loginResponse = courierClient.login(CourierCredentials.from(courier));
        loginResponse.then().statusCode(SC_OK_200);
        courierId = loginResponse.then().extract().path("id");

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
        Response createOrderResponse = orderClient.create(order);
        createOrderResponse.then().statusCode(SC_CREATED_201);
        orderTrack = createOrderResponse.then().extract().path("track");

        int maxAttempts = 5;
        for (int i = 0; i < maxAttempts; i++) {
            try {
                Response getOrderResponse = orderClient.getOrderByTrack(orderTrack);
                if (getOrderResponse.getStatusCode() == SC_OK_200) {
                    orderId = getOrderResponse.then().extract().path("order.id");
                    break;
                }
            } catch (Exception e) {
                // Игнорируем ошибки и пробуем снова
            }

            if (i < maxAttempts - 1) {
                try {
                    TimeUnit.SECONDS.sleep(2);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }

        if (orderId == 0) {
            throw new RuntimeException("Не удалось получить orderId после " + maxAttempts + " попыток");
        }
    }

    @After
    public void cleanUp() {
        if (courierId != 0) {
            courierClient.delete(courierId);
        }
    }

    @Test
    @DisplayName("Успешное принятие заказа")
    @Description("Проверка успешного принятия заказа курьером")
    public void acceptOrderSuccess() {
        Response response = orderClient.acceptOrder(orderId, courierId);

        response.then()
                .statusCode(SC_OK_200)
                .body("ok", equalTo(true));
    }

    @Test
    @DisplayName("Принятие заказа без ID курьера")
    @Description("Проверка принятия заказа без указания ID курьера")
    public void acceptOrderWithoutCourierIdError() {
        Response response = orderClient.acceptOrder(orderId, 0);

        response.then()
                .statusCode(SC_NOT_FOUND_404);
    }

    @Test
    @DisplayName("Принятие заказа с неверным ID курьера")
    @Description("Проверка принятия заказа с несуществующим ID курьера")
    public void acceptOrderWithInvalidCourierIdError() {
        Response response = orderClient.acceptOrder(orderId, 999999);

        response.then()
                .statusCode(SC_NOT_FOUND_404);
    }

    @Test
    @DisplayName("Принятие заказа без номера заказа")
    @Description("Проверка принятия заказа без указания номера")
    public void acceptOrderWithoutOrderIdError() {
        Response response = orderClient.acceptOrder(0, courierId);

        response.then()
                .statusCode(SC_NOT_FOUND_404);
    }

    @Test
    @DisplayName("Принятие несуществующего заказа")
    @Description("Проверка принятия заказа с несуществующим номером")
    public void acceptNonExistentOrderError() {
        Response response = orderClient.acceptOrder(999999, courierId);

        response.then()
                .statusCode(SC_NOT_FOUND_404);
    }
}