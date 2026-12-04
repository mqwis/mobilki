package com.example.pz20;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;

import androidx.fragment.app.Fragment;

public class AnimeImageFragment extends Fragment {

    // Создаёт разметку фрагмента
    @Override
    public View onCreateView(
            LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState) {

        View view = inflater.inflate(
                R.layout.fragment_anime_image,
                container,
                false
        );

        Init(view);

        return view;
    }

    // Запускает анимацию изображения
    private void Init(View view) {

        Animation animation = AnimationUtils.loadAnimation(
                requireContext(),
                R.anim.logo_rotate_animation
        );

        ImageView image = view.findViewById(R.id.imageForLoaded);

        image.startAnimation(animation);
    }
}