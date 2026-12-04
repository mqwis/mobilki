package com.example.pz20;

import android.media.MediaPlayer;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

public class LoadedUserDataActivity extends AppCompatActivity {

    private MediaPlayer mPlayer;

    // Создаёт экран и запускает звук
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_loaded_user_data);

        Init();
    }

    // Настраивает и запускает аудио
    private void Init() {

        mPlayer = MediaPlayer.create(this, R.raw.noise);

        if (mPlayer != null) {
            // Устанавливает громкость
            mPlayer.setVolume(0.2f, 0.2f);

            // Включает повторение
            mPlayer.setLooping(true);

            // Запускает звук
            mPlayer.start();
        }
    }

    // Возобновляет воспроизведение
    @Override
    protected void onResume() {
        super.onResume();

        if (mPlayer != null && !mPlayer.isPlaying()) {
            mPlayer.start();
        }
    }

    // Приостанавливает звук
    @Override
    protected void onPause() {
        super.onPause();

        if (mPlayer != null && mPlayer.isPlaying()) {
            mPlayer.pause();
        }
    }

    // Освобождает ресурсы проигрывателя
    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (mPlayer != null) {
            mPlayer.release();
            mPlayer = null;
        }
    }
}