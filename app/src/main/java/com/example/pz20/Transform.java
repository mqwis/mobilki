package com.example.pz20;

import android.content.SharedPreferences;
public class Transform {
    // Название файла настроек
    public static final String APP_PREFERENCES = "mysettings";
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
    // Сохраняет логин и пароль пользователя
    public static void SaveUser(
            SharedPreferences sp,
            String login,
            String password
    ) {
        SharedPreferences.Editor editor = sp.edit();

        editor.putString(UserStaticInfo.LOGIN, login);
        editor.putString(UserStaticInfo.PASSWORD, password);

        editor.apply();
    }

}
