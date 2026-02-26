package ru.yandex.praktikum.config;

import static org.apache.http.HttpStatus.*;

public class Config {
    public static final String BASE_URL = "http://qa-scooter.praktikum-services.ru";

    // HTTP статус коды
    public static final int SC_CREATED_201 = SC_CREATED;
    public static final int SC_OK_200 = SC_OK;
    public static final int SC_BAD_REQUEST_400 = SC_BAD_REQUEST;
    public static final int SC_NOT_FOUND_404 = SC_NOT_FOUND;
    public static final int SC_CONFLICT_409 = SC_CONFLICT;
}