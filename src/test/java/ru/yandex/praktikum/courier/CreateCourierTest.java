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

import static org.hamcrest.Matchers.*;
import static ru.yandex.praktikum.config.Config.*;

@RunWith(AllureListener.class)
public class CreateCourierTest {
    private CourierClient courierClient;
    private Courier courier;
    private int courierId;

    @Before
    public void setUp() {
        courierClient = new CourierClient();
        courier = new Courier("ninja" + System.currentTimeMillis(), "1234", "saske");
    }

    @After
    public void cleanUp() {
        if (courierId != 0) {
            courierClient.delete(courierId);
        }
    }

    @Test
    @DisplayName("Создание курьера")
    @Description("Проверка успешного создания курьера")
    public void createCourierSuccess() {
        Response response = courierClient.create(courier);

        response.then()
                .statusCode(SC_CREATED_201)
                .body("ok", equalTo(true));

        Response loginResponse = courierClient.login(CourierCredentials.from(courier));
        loginResponse.then().statusCode(SC_OK_200);
        courierId = loginResponse.then().extract().path("id");
    }

    @Test
    @DisplayName("Нельзя создать двух одинаковых курьеров")
    @Description("Проверка создания дубликата курьера")
    public void createDuplicateCourierError() {
        courierClient.create(courier);
        Response loginResponse = courierClient.login(CourierCredentials.from(courier));
        courierId = loginResponse.then().extract().path("id");

        Response response = courierClient.create(courier);

        response.then()
                .statusCode(SC_CONFLICT_409)
                .body("message", equalTo("Этот логин уже используется. Попробуйте другой."));
    }

    @Test
    @DisplayName("Создание курьера без пароля")
    @Description("Проверка создания курьера без пароля")
    public void createCourierWithoutPasswordError() {
        Courier courierWithoutPassword = new Courier("ninja" + System.currentTimeMillis(), null);

        Response response = courierClient.create(courierWithoutPassword);

        response.then()
                .statusCode(SC_BAD_REQUEST_400)
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }

    @Test
    @DisplayName("Создание курьера без логина")
    @Description("Проверка создания курьера без логина")
    public void createCourierWithoutLoginError() {
        Courier courierWithoutLogin = new Courier(null, "1234");

        Response response = courierClient.create(courierWithoutLogin);

        response.then()
                .statusCode(SC_BAD_REQUEST_400)
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }

    @Test
    @DisplayName("Создание курьера с существующим логином")
    @Description("Проверка создания курьера с уже существующим логином")
    public void createCourierWithExistingLoginError() {
        courierClient.create(courier);
        Response loginResponse = courierClient.login(CourierCredentials.from(courier));
        courierId = loginResponse.then().extract().path("id");

        Courier newCourier = new Courier(courier.getLogin(), "newpass", "newname");
        Response response = courierClient.create(newCourier);

        response.then()
                .statusCode(SC_CONFLICT_409)
                .body("message", equalTo("Этот логин уже используется. Попробуйте другой."));
    }
}