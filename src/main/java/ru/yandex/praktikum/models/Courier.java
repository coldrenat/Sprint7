package ru.yandex.praktikum.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Courier {
    private String login;
    private String password;
    private String firstName;

    // Конструктор с двумя параметрами (без firstName)
    public Courier(String login, String password) {
        this.login = login;
        this.password = password;
    }
}