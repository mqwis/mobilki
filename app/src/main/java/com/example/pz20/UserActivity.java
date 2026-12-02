package com.example.pz20;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;

public class UserActivity extends Activity {

    private EditText NameTextView;
    private EditText StateTextView;
    private EditText AgeTextView;

    private User activeUser;
    private int userPosition;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user);

        Init();
    }

    private void Init() {

        NameTextView = findViewById(R.id.NameTextView);
        StateTextView = findViewById(R.id.StateTextView);
        AgeTextView = findViewById(R.id.AgeTextView);

        userPosition = getIntent().getIntExtra("position", -1);

        if (userPosition == -1 ||
                userPosition >= UserStaticInfo.userList.size()) {
            finish();
            return;
        }

        activeUser = UserStaticInfo.userList.get(userPosition);

        setUserInfo();
    }

    private void setUserInfo() {

        NameTextView.setText(activeUser.getName());

        StateTextView.setText(activeUser.getState());

        AgeTextView.setText(String.valueOf(activeUser.getAge()));

    }

    public void Save(View view) {

        // Изменяем параметры пользователя
        activeUser.setName(NameTextView.getText().toString());

        activeUser.setState(StateTextView.getText().toString());

        String age = AgeTextView.getText().toString();

        activeUser.setAge(
                Transform.parseIntOrDefault(age, activeUser.getAge())
        );

        String state = activeUser.getState();

        if (state.equalsIgnoreCase("В сети")) {
            activeUser.setStateSignal(1);
        } else if (state.equalsIgnoreCase("Отошёл")) {
            activeUser.setStateSignal(2);
        } else if (state.equalsIgnoreCase("Не в сети")) {
            activeUser.setStateSignal(0);
        }

        // Обновляем список
        MainActivity.UpdateListAndUserPanel(activeUser);

        // Закрываем активность
        finish();
    }

    public void Back(View view) {

        finish();

    }
}
