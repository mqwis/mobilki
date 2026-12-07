package com.example.pz20;

import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class LoadedUserDataActivity extends AppCompatActivity {

    private MediaPlayer mPlayer;
    private boolean isLoading = true;

    // Создаёт экран загрузки и запускает загрузку профиля
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_loaded_user_data);

        Init();
        LoadUserData();
    }

    // Запускает звук загрузки
    private void Init() {
        mPlayer = MediaPlayer.create(this, R.raw.noise);

        if (mPlayer != null) {
            mPlayer.setVolume(0.2f, 0.2f);
            mPlayer.setLooping(true);
            mPlayer.start();
        }
    }

    // Загружает профиль пользователя из Firebase
    private void LoadUserData() {

        String profileId = UserStaticInfo.profileId;

        if (profileId == null || profileId.isEmpty()) {
            ShowError("Не удалось получить ID пользователя");
            return;
        }

        FirebaseDatabase database = FirebaseDatabase.getInstance(
                "https://pz20-b2134-default-rtdb.firebaseio.com"
        );

        DatabaseReference profileRef = database
                .getReference(UserStaticInfo.USERS_PROFILE_INFO)
                .child(profileId);

        profileRef.addListenerForSingleValueEvent(
                new ValueEventListener() {

                    // Вызывается после загрузки профиля
                    @Override
                    public void onDataChange(DataSnapshot snapshot) {

                        if (snapshot.exists()) {

                            String name = snapshot.child("name").getValue(String.class);
                            String state = snapshot.child("state").getValue(String.class);
                            Object age = snapshot.child("age").getValue();

                            OpenMainActivity(name, state, age);

                        } else {
                            ShowError("Профиль пользователя не найден");
                        }
                    }

                    // Вызывается при ошибке Firebase
                    @Override
                    public void onCancelled(DatabaseError error) {
                        ShowError("Ошибка загрузки данных пользователя");
                    }
                }
        );
    }

    // Открывает главный экран приложения
    private void OpenMainActivity(String name, String state, Object age) {

        isLoading = false;
        StopSound();

        Intent intent = new Intent(
                LoadedUserDataActivity.this,
                MainActivity.class
        );

        intent.putExtra("userName", name);
        intent.putExtra("userState", state);
        intent.putExtra("userAge", String.valueOf(age));

        startActivity(intent);
        finish();
    }

    // Показывает ошибку и возвращает к авторизации
    private void ShowError(String message) {

        isLoading = false;
        StopSound();

        Toast.makeText(this, message, Toast.LENGTH_LONG).show();

        Intent intent = new Intent(
                LoadedUserDataActivity.this,
                SignActivity.class
        );

        startActivity(intent);
        finish();
    }

    // Останавливает и освобождает звук
    private void StopSound() {

        if (mPlayer != null) {
            if (mPlayer.isPlaying()) {
                mPlayer.stop();
            }

            mPlayer.release();
            mPlayer = null;
        }
    }

    // Возобновляет звук, пока идёт загрузка
    @Override
    protected void onResume() {
        super.onResume();

        if (isLoading && mPlayer != null && !mPlayer.isPlaying()) {
            mPlayer.start();
        }
    }

    // Приостанавливает звук
    @Override
    protected void onPause() {
        super.onPause();

        if (isLoading && mPlayer != null && mPlayer.isPlaying()) {
            mPlayer.pause();
        }
    }

    // Освобождает ресурсы
    @Override
    protected void onDestroy() {
        super.onDestroy();

        StopSound();
    }
}
