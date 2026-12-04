package com.example.pz20;

import java.util.ArrayList;
import java.util.List;

public class UserStaticInfo {

    public static List<User> userList = new ArrayList<>();

    public static final String USERS_SIGN_IN_INFO = "UsersSignInInfo";
    public static final String USERS_PROFILE_INFO = "UsersProfileInfo";

    public static final String PASSWORD = "password";
    public static final String PROFILE_ID = "profileId";

    public static final String NAME = "name";
    public static final String AGE = "age";
    public static final String STATE = "state";

    public static String profileId;
    // Ключ для сохранения логина
    public static final String LOGIN = "login";


    public UserStaticInfo() {

        if (userList.isEmpty()) {
            addUsersInList();
        }

    }

    private void addUsersInList() {

        userList.add(new User("Александр", "В сети", 20, 1));
        userList.add(new User("Мария", "Не в сети", 19, 0));
        userList.add(new User("Дмитрий", "Отошёл", 22, 2));
        userList.add(new User("Екатерина", "В сети", 18, 1));
        userList.add(new User("Иван", "Не в сети", 21, 0));
        userList.add(new User("Анна", "В сети", 20, 1));

    }
}
