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

import android.view.animation.Animation;
import android.view.animation.AnimationUtils;

import android.content.Context;
import android.content.SharedPreferences;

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
        // Загружает сохранённые данные при запуске
        CheckSignInInfo();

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
    // Вызывается кнопкой входа
    public void SignIn(View view) {
        SignIn();
    }

    // Выполняет вход в приложение
    public void SignIn() {
    // Выполняет вход в приложение
    String login = Transform.getLogin(
                LoginTextView.getText().toString()
        );

        String password = PasswordTextView.getText().toString();

        // Проверяем пустые поля
        if (EditTextNullWithAnimation(PasswordTextView) |
                EditTextNullWithAnimation(LoginTextView)) {

            Toast.makeText(
                    this,
                    getString(R.string.NullParametersMessage),
                    Toast.LENGTH_SHORT
            ).show();

            vibrate();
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
                                goNext(id.toString(),login,password);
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

        // Проверяем все поля и анимируем пустые
        boolean empty =
                EditTextNullWithAnimation(NewLoginTextView) |
                        EditTextNullWithAnimation(NewPasswordTextView) |
                        EditTextNullWithAnimation(NewAgeTextView) |
                        EditTextNullWithAnimation(NewNameTextView) |
                        EditTextNullWithAnimation(NewStateTextView);

        if (empty) {
            Toast.makeText(
                    this,
                    getString(R.string.NullParametersMessage),
                    Toast.LENGTH_SHORT
            ).show();

            vibrate();
            return;
        }

        String login = getNewLogin().trim();
        String password = getNewPassword();
        String name = getNewName().trim();
        String state = getNewState().trim();
        int age = getNewAge();

        if (age <= 0) {
            EditTextNullWithAnimation(NewAgeTextView);

            Toast.makeText(
                    this,
                    "Введите корректный возраст",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // Проверяем существование пользователя
        DatabaseReference myRef = database
                .getReference(UserStaticInfo.USERS_SIGN_IN_INFO)
                .child(login);

        myRef.addListenerForSingleValueEvent(new ValueEventListener() {

            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {

                // Если пользователь не существует
                if (!dataSnapshot.child("password").exists()) {

                    // Создаём ID профиля
                    DatabaseReference profileRef = database
                            .getReference(UserStaticInfo.USERS_PROFILE_INFO)
                            .push();

                    String profileId = profileRef.getKey();

                    if (profileId == null) {
                        Toast.makeText(
                                SignActivity.this,
                                "Ошибка создания профиля",
                                Toast.LENGTH_SHORT
                        ).show();
                        return;
                    }

                    // Сохраняем профиль
                    Map<String, Object> profileData = new HashMap<>();
                    profileData.put("name", name);
                    profileData.put("age", age);
                    profileData.put("state", state);

                    Map<String, Object> signInData = new HashMap<>();
                    signInData.put("password", password);
                    signInData.put("profileId", profileId);

                    profileRef.setValue(profileData)
                            .addOnSuccessListener(unused -> {

                                myRef.setValue(signInData)
                                        .addOnSuccessListener(unused2 -> {

                                            Toast.makeText(
                                                    SignActivity.this,
                                                    "Регистрация успешна!",
                                                    Toast.LENGTH_SHORT
                                            ).show();

                                            goNext(profileId, login, password);
                                        });
                            });

                } else {

                    // Пользователь уже существует
                    Toast.makeText(
                            SignActivity.this,
                            getString(R.string.UserExistMessage),
                            Toast.LENGTH_SHORT
                    ).show();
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

    // Переходит на экран загрузки
    private void goNext(String profileId, String login, String password) {

        // Сохраняет данные пользователя
        Transform.SaveUser(
                getSharedPreferences(
                        Transform.APP_PREFERENCES,
                        Context.MODE_PRIVATE
                ),
                login,
                password
        );

        UserStaticInfo.profileId = profileId;

        // Переходит на экран загрузки
        Intent intent = new Intent(
                SignActivity.this,
                LoadedUserDataActivity.class
        );

        startActivity(intent);

        // Закрывает окно авторизации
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
    // Проверяет пустое поле и запускает анимацию
    private boolean EditTextNullWithAnimation(EditText editText) {

        boolean isEmpty = editText.getText().toString().trim().isEmpty();

        if (isEmpty) {
            Animation animation = AnimationUtils.loadAnimation(
                    this,
                    R.anim.error_edit
            );

            editText.startAnimation(animation);
        }

        return isEmpty;
    }
    // Проверяет наличие сохранённых данных и заполняет поля
    private void CheckSignInInfo() {

        SharedPreferences sp = getSharedPreferences(
                Transform.APP_PREFERENCES,
                Context.MODE_PRIVATE
        );

        String login = sp.getString(
                UserStaticInfo.LOGIN,
                ""
        );

        String password = sp.getString(
                UserStaticInfo.PASSWORD,
                ""
        );

        LoginTextView.setText(login);
        PasswordTextView.setText(password);
        SignIn(LoginTextView);
    }
}
