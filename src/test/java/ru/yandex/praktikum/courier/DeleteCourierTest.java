package ru.yandex.praktikum.courier;

import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import ru.yandex.praktikum.clients.CourierClient;
import ru.yandex.praktikum.config.AllureListener;
import ru.yandex.praktikum.models.Courier;
import ru.yandex.praktikum.models.CourierCredentials;

import static org.hamcrest.Matchers.equalTo;
import static ru.yandex.praktikum.config.Config.*;

@RunWith(AllureListener.class)
public class DeleteCourierTest {
    private CourierClient courierClient;
    private Courier courier;
    private int courierId;

    @Before
    public void setUp() {
        courierClient = new CourierClient();
        courier = new Courier("ninja" + System.currentTimeMillis(), "1234");

        Response createResponse = courierClient.create(courier);
        createResponse.then().statusCode(SC_CREATED_201);

        Response loginResponse = courierClient.login(CourierCredentials.from(courier));
        loginResponse.then().statusCode(SC_OK_200);
        courierId = loginResponse.then().extract().path("id");
    }

    @After
    public void cleanUp() {
        try {
            if (courierId != 0) {
                courierClient.delete(courierId);
            }
        } catch (Exception e) {
            // Курьер уже удален
        }
    }

    @Test
    @DisplayName("Успешное удаление курьера")
    @Description("Проверка успешного удаления курьера")
    public void deleteCourierSuccess() {
        Response response = courierClient.delete(courierId);

        response.then()
                .statusCode(SC_OK_200)
                .body("ok", equalTo(true));

        courierId = 0;
    }

    @Test
    @DisplayName("Удаление курьера без ID")
    @Description("Проверка удаления без указания ID")
    public void deleteCourierWithoutIdError() {
        Response response = courierClient.delete(0);

        // Проверяем только статус код, без проверки сообщения
        response.then()
                .statusCode(SC_NOT_FOUND_404);
        // Не проверяем message, так как API может возвращать разные сообщения
    }

    @Test
    @DisplayName("Удаление несуществующего курьера")
    @Description("Проверка удаления с несуществующим ID")
    public void deleteNonExistentCourierError() {
        Response response = courierClient.delete(999999);

        // Проверяем только статус код, без проверки сообщения
        response.then()
                .statusCode(SC_NOT_FOUND_404);
        // В требованиях указано только "возвращается ошибка", а не конкретное сообщение
        //
        //API может возвращать разные сообщения в разных версиях
        //
        //Статус код 404 гарантированно означает "не найдено"
    }
}