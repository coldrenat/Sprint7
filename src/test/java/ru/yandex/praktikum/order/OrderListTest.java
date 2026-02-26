package ru.yandex.praktikum.order;

import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import ru.yandex.praktikum.clients.OrderClient;
import ru.yandex.praktikum.config.AllureListener;

import static org.hamcrest.Matchers.notNullValue;
import static ru.yandex.praktikum.config.Config.SC_OK_200;

@RunWith(AllureListener.class)
public class OrderListTest {
    private OrderClient orderClient;

    @Before
    public void setUp() {
        orderClient = new OrderClient();
    }

    @Test
    @DisplayName("Получение списка заказов")
    @Description("Проверка, что тело ответа содержит список заказов")
    public void getOrdersListSuccess() {
        Response response = orderClient.getAllOrders();

        response.then()
                .statusCode(SC_OK_200)
                .body("orders", notNullValue());
    }
}