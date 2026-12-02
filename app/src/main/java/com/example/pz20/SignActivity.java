package com.example.pz20;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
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

public class SignActivity extends AppCompatActivity {

    private EditText LoginTextView;
    private EditText PasswordTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign);

        LoginTextView = findViewById(R.id.LoginTextView);
        PasswordTextView = findViewById(R.id.PasswordTextView);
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

        FirebaseDatabase database = FirebaseDatabase.getInstance(
                "https://pz20-b2134-default-rtdb.firebaseio.com"
        );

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

    // Получает пароль
    private String getPassword() {
        return PasswordTextView.getText().toString();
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
