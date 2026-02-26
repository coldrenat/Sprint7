package ru.yandex.praktikum.clients;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import ru.yandex.praktikum.models.Order;

import static io.restassured.RestAssured.given;

public class OrderClient extends BaseClient {
    private static final String ORDER_PATH = "/api/v1/orders/";
    private static final String ACCEPT_ORDER_PATH = "/api/v1/orders/accept/";
    private static final String TRACK_ORDER_PATH = "/api/v1/orders/track";

    @Step("Создание заказа")
    public Response create(Order order) {
        return given()
                .spec(getBaseSpec())
                .body(order)
                .when()
                .post(ORDER_PATH);
    }

    @Step("Получение списка заказов")
    public Response getAllOrders() {
        return given()
                .spec(getBaseSpec())
                .when()
                .get(ORDER_PATH);
    }

    @Step("Принятие заказа курьером")
    public Response acceptOrder(int orderId, int courierId) {
        return given()
                .spec(getBaseSpec())
                .queryParam("courierId", courierId)
                .when()
                .put(ACCEPT_ORDER_PATH + orderId);
    }

    @Step("Получение заказа по его номеру")
    public Response getOrderByTrack(int track) {
        return given()
                .spec(getBaseSpec())
                .queryParam("t", track)
                .when()
                .get(TRACK_ORDER_PATH);
    }
}