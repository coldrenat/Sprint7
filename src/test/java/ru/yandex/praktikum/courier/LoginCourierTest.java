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
public class LoginCourierTest {
    private CourierClient courierClient;
    private Courier courier;
    private int courierId;

    @Before
    public void setUp() {
        courierClient = new CourierClient();
        courier = new Courier("ninja" + System.currentTimeMillis(), "1234", "saske");

        Response createResponse = courierClient.create(courier);
        createResponse.then().statusCode(SC_CREATED_201);

        Response loginResponse = courierClient.login(CourierCredentials.from(courier));
        loginResponse.then().statusCode(SC_OK_200);
        courierId = loginResponse.then().extract().path("id");
    }

    @After
    public void cleanUp() {
        if (courierId != 0) {
            courierClient.delete(courierId);
        }
    }

    @Test
    @DisplayName("Успешная авторизация курьера")
    @Description("Проверка успешного логина курьера")
    public void loginCourierSuccess() {
        CourierCredentials credentials = CourierCredentials.from(courier);

        Response response = courierClient.login(credentials);

        response.then()
                .statusCode(SC_OK_200)
                .body("id", notNullValue());
    }

    @Test
    @DisplayName("Авторизация с неправильным паролем")
    @Description("Проверка авторизации с неверным паролем")
    public void loginCourierWithWrongPasswordError() {
        CourierCredentials wrongCredentials = new CourierCredentials(courier.getLogin(), "wrongpass");

        Response response = courierClient.login(wrongCredentials);

        response.then()
                .statusCode(SC_NOT_FOUND_404)
                .body("message", equalTo("Учетная запись не найдена"));
    }

    @Test
    @DisplayName("Авторизация без пароля")
    @Description("Проверка авторизации без указания пароля")
    public void loginCourierWithoutPasswordError() {
        CourierCredentials credentialsWithoutPassword = new CourierCredentials(courier.getLogin(), "");

        Response response = courierClient.login(credentialsWithoutPassword);

        response.then()
                .statusCode(SC_BAD_REQUEST_400)
                .body("message", equalTo("Недостаточно данных для входа"));
    }

    @Test
    @DisplayName("Авторизация без логина")
    @Description("Проверка авторизации без указания логина")
    public void loginCourierWithoutLoginError() {
        CourierCredentials credentialsWithoutLogin = new CourierCredentials("", "1234");

        Response response = courierClient.login(credentialsWithoutLogin);

        response.then()
                .statusCode(SC_BAD_REQUEST_400)
                .body("message", equalTo("Недостаточно данных для входа"));
    }

    @Test
    @DisplayName("Авторизация несуществующего курьера")
    @Description("Проверка авторизации с несуществующим логином")
    public void loginNonExistentCourierError() {
        CourierCredentials nonExistentCredentials = new CourierCredentials("nonexistent" + System.currentTimeMillis(), "pass");

        Response response = courierClient.login(nonExistentCredentials);

        response.then()
                .statusCode(SC_NOT_FOUND_404)
                .body("message", equalTo("Учетная запись не найдена"));
    }
}