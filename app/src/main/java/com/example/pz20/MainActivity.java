package com.example.pz20;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ListView;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.util.List;

public class MainActivity extends Activity {
    private static List<User> userList;
    private static UserListAdapter userListAdapter;

    private ListView listView;
    private FrameLayout userPanel;

    private static TextView NameTextView;
    private static TextView StateTextView;
    private static TextView AgeTextView;

    private int positionActiveUser;

    // Создаёт главный экран
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        Init();
    }

    // Находит элементы экрана и загружает пользователей
    private void Init() {
        listView = findViewById(R.id.listView);
        userPanel = findViewById(R.id.userPanel);
        NameTextView = findViewById(R.id.NameTextView);
        StateTextView = findViewById(R.id.StateTextView);
        AgeTextView = findViewById(R.id.AgeTextView);

        new UserStaticInfo();
        userList = UserStaticInfo.userList;

        userListAdapter = new UserListAdapter(this, userList);
        listView.setAdapter(userListAdapter);

        listView.setOnItemClickListener((parent, view, position, id) -> {
            positionActiveUser = position;
            InitPanel(userList.get(position));
            UserVisibility(true);
        });
    }

    // Показывает информацию о пользователе
    private static void InitPanel(User user) {
        NameTextView.setText(user.getName());
        StateTextView.setText(user.getState());
        AgeTextView.setText(String.valueOf(user.getAge()));
    }

    // Показывает или скрывает панель пользователя
    private void UserVisibility(boolean visibility) {
        if (visibility) {
            userPanel.setVisibility(View.VISIBLE);
        } else {
            userPanel.setVisibility(View.GONE);
        }
    }

    // Возвращает к списку пользователей
    public void BackToList(View view) {
        UserVisibility(false);
    }

    // Открывает редактирование профиля
    public void EditUser(View view) {
        GoToUserProfile(positionActiveUser);
    }

    // Переходит к профилю выбранного пользователя
    private void GoToUserProfile(int position) {
        Intent intent = new Intent(MainActivity.this, UserActivity.class);
        intent.putExtra("position", position);
        startActivity(intent);
    }

    // Открывает чат с выбранным пользователем
    public void OpenChat(View view) {
        User user = userList.get(positionActiveUser);

        Intent intent = new Intent(MainActivity.this, ChatActivity.class);
        intent.putExtra("userName", user.getName());

        startActivity(intent);
    }

    // Обновляет список и панель пользователя
    public static void UpdateListAndUserPanel(User user) {
        userListAdapter.notifyDataSetChanged();
        InitPanel(user);
    }
}