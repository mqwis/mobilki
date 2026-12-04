package com.example.pz20;

import android.os.Bundle;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

public class LoadedUserDataActivity extends AppCompatActivity {

    // Запускает экран загрузки
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_loaded_user_data);

        Init();
    }

    // Запускает анимацию изображения
    private void Init() {

        Animation animation = AnimationUtils.loadAnimation(
                this,
                R.anim.logo_rotate_animation
        );

        ImageView image = findViewById(R.id.imageForLoaded);

        image.startAnimation(animation);
    }
}