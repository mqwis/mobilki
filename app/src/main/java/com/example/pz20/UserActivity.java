package com.example.pz20;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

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

        String name = NameTextView.getText().toString().trim();
        String state = StateTextView.getText().toString().trim();
        String ageText = AgeTextView.getText().toString().trim();

        if (name.isEmpty() || state.isEmpty() || ageText.isEmpty()) {
            Toast.makeText(this, "Заполните все поля",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        int age;

        try {
            age = Integer.parseInt(ageText);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Введите правильный возраст",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (age <= 0 || age > 120) {
            Toast.makeText(this, "Введите возраст от 1 до 120",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        activeUser.setName(name);
        activeUser.setState(state);
        activeUser.setAge(age);

        if (state.equalsIgnoreCase("В сети")) {
            activeUser.setStateSignal(1);
        } else if (state.equalsIgnoreCase("Отошёл")) {
            activeUser.setStateSignal(2);
        } else if (state.equalsIgnoreCase("Не в сети")) {
            activeUser.setStateSignal(0);
        }

        Toast.makeText(this, "Данные сохранены",
                Toast.LENGTH_SHORT).show();

        finish();
    }

    public void Back(View view) {

        finish();

    }
}
