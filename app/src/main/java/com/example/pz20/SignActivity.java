package com.example.pz20;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TabHost;
import android.widget.Toast;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;
import java.util.Map;

public class SignActivity extends AppCompatActivity {

    private EditText LoginTextView;
    private EditText PasswordTextView;

    // Поля регистрации
    private EditText NewLoginTextView;
    private EditText NewPasswordTextView;
    private EditText NewAgeTextView;
    private EditText NewNameTextView;
    private EditText NewStateTextView;

    private TabHost tabHost;

    // Подключение к Firebase
    private FirebaseDatabase database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign);

        // Инициализация Firebase
        database = FirebaseDatabase.getInstance(
                "https://pz20-b2134-default-rtdb.firebaseio.com"
        );

        // Инициализация полей входа
        LoginTextView = findViewById(R.id.LoginTextView);
        PasswordTextView = findViewById(R.id.PasswordTextView);

        // Инициализация полей регистрации
        NewLoginTextView = findViewById(R.id.NewLoginTextView);
        NewPasswordTextView = findViewById(R.id.NewPasswordTextView);
        NewAgeTextView = findViewById(R.id.NewAgeTextView);
        NewNameTextView = findViewById(R.id.NewNameTextView);
        NewStateTextView = findViewById(R.id.NewStateTextView);

        // Инициализация вкладок
        tabHost = findViewById(R.id.tabHost);
        tabHost.setup();

        TabHost.TabSpec tabSpec;

        tabSpec = tabHost.newTabSpec("tag1");
        tabSpec.setIndicator("Вход");
        tabSpec.setContent(R.id.tabSignIn);
        tabHost.addTab(tabSpec);

        tabSpec = tabHost.newTabSpec("tag2");
        tabSpec.setIndicator("Регистрация");
        tabSpec.setContent(R.id.tabSignUp);
        tabHost.addTab(tabSpec);
    }

    // Выполняет вход в приложение
    public void SignIn(View view) {

        String login = Transform.getLogin(
                LoginTextView.getText().toString()
        );

        String password = PasswordTextView.getText().toString();

        if (Transform.isEmpty(login) || Transform.isEmpty(password)) {
            vibrate();

            Toast.makeText(
                    this,
                    getString(R.string.NullParametersMessage),
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        DatabaseReference myRef = database.getReference(
                UserStaticInfo.USERS_SIGN_IN_INFO
        );

        myRef.child(login).addListenerForSingleValueEvent(
                new ValueEventListener() {

                    @Override
                    public void onDataChange(DataSnapshot dataSnapshot) {

                        Object value = dataSnapshot
                                .child(UserStaticInfo.PASSWORD)
                                .getValue();

                        if (value != null &&
                                value.toString().equals(password)) {

                            Object id = dataSnapshot
                                    .child(UserStaticInfo.PROFILE_ID)
                                    .getValue();

                            if (id != null) {
                                goNext(id.toString());
                            } else {
                                CantSignIn();
                            }

                        } else {
                            CantSignIn();
                        }
                    }

                    @Override
                    public void onCancelled(DatabaseError error) {
                        Toast.makeText(
                                SignActivity.this,
                                "Ошибка подключения к Firebase",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                }
        );
    }

    // Выполняет регистрацию пользователя
    public void SignUp(View view) {

        String login = getNewLogin().trim();
        String password = getNewPassword();
        String name = getNewName().trim();
        String state = getNewState().trim();
        int age = getNewAge();

        if (Transform.isEmpty(login) ||
                Transform.isEmpty(password) ||
                Transform.isEmpty(name) ||
                Transform.isEmpty(state) ||
                age <= 0) {

            vibrate();

            Toast.makeText(
                    this,
                    "Заполните все поля правильно!",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // Создаём уникальный ID профиля
        DatabaseReference profileRef = database
                .getReference(UserStaticInfo.USERS_PROFILE_INFO)
                .push();

        String profileId = profileRef.getKey();

        if (profileId == null) {
            Toast.makeText(
                    this,
                    "Не удалось создать профиль",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        // Данные профиля
        Map<String, Object> profileData = new HashMap<>();
        profileData.put("name", name);
        profileData.put("age", age);
        profileData.put("state", state);

        // Данные авторизации
        Map<String, Object> signInData = new HashMap<>();
        signInData.put("password", password);
        signInData.put("profileId", profileId);

        // Сохраняем профиль в Firebase
        profileRef.setValue(profileData)
                .addOnSuccessListener(unused -> {

                    // Сохраняем данные для входа
                    database.getReference(
                                    UserStaticInfo.USERS_SIGN_IN_INFO
                            ).child(login).setValue(signInData)
                            .addOnSuccessListener(unused2 -> {

                                Toast.makeText(
                                        SignActivity.this,
                                        "Регистрация успешна!",
                                        Toast.LENGTH_SHORT
                                ).show();

                                // Переключаемся на вкладку входа
                                LoginTextView.setText(login);
                                tabHost.setCurrentTab(0);

                            })
                            .addOnFailureListener(error -> {
                                Toast.makeText(
                                        SignActivity.this,
                                        "Ошибка сохранения авторизации",
                                        Toast.LENGTH_SHORT
                                ).show();
                            });
                })
                .addOnFailureListener(error -> {
                    Toast.makeText(
                            SignActivity.this,
                            "Ошибка сохранения профиля",
                            Toast.LENGTH_SHORT
                    ).show();
                });
    }

    // Получает новый логин
    private String getNewLogin() {
        return NewLoginTextView.getText().toString();
    }

    // Получает новый пароль
    private String getNewPassword() {
        return NewPasswordTextView.getText().toString();
    }

    // Получает возраст
    private int getNewAge() {
        return Transform.parseIntOrDefault(
                NewAgeTextView.getText().toString(),
                0
        );
    }

    // Получает имя
    private String getNewName() {
        return NewNameTextView.getText().toString();
    }

    // Получает статус
    private String getNewState() {
        return NewStateTextView.getText().toString();
    }

    // Переходит на главный экран
    private void goNext(String profileId) {

        UserStaticInfo.profileId = profileId;

        Intent intent = new Intent(
                SignActivity.this,
                MainActivity.class
        );

        startActivity(intent);
        finish();
    }

    // Показывает ошибку авторизации
    private void CantSignIn() {

        Toast.makeText(
                SignActivity.this,
                "Неверный логин или пароль",
                Toast.LENGTH_SHORT
        ).show();
    }

    // Вызывает вибрацию
    private void vibrate() {

        Vibrator vibrator = (Vibrator) getSystemService(VIBRATOR_SERVICE);

        if (vibrator != null && vibrator.hasVibrator()) {

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(
                        VibrationEffect.createOneShot(
                                200,
                                VibrationEffect.DEFAULT_AMPLITUDE
                        )
                );
            } else {
                vibrator.vibrate(200);
            }
        }
    }
}
