package com.example.pz20;

public class Transform {

    // Перевод строки в число
    public static int parseIntOrDefault(String whatParse, int defaultValue) {

        int parse;

        try {

            parse = Integer.parseInt(whatParse);

        } catch (NumberFormatException e) {

            parse = defaultValue;

        }

        return parse;
    }

    // Проверяет, пустая ли строка
    public static boolean isEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }

    // Проверяет, можно ли использовать логин
    public static String getLogin(String login) {
        return login.trim();
    }

}
