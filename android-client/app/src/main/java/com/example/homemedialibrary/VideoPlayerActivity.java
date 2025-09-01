package com.example.homemedialibrary;

import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.MediaController;
import android.widget.Toast;
import android.widget.VideoView;

import androidx.appcompat.app.AppCompatActivity;

public class VideoPlayerActivity extends AppCompatActivity {

    private static final String BASE_URL = "http://172.20.10.2:8081/api/values/";
    private VideoView videoView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        FrameLayout rootLayout = new FrameLayout(this);

        videoView = new VideoView(this);
        FrameLayout.LayoutParams videoParams = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
        );
        videoParams.gravity = Gravity.CENTER;
        videoView.setLayoutParams(videoParams);
        videoView.setZ(0); // под кнопкой
        rootLayout.addView(videoView);
        rootLayout.setBackgroundColor(0xFF000000); // Чёрный фон



        Button exitButton = new Button(this);
        exitButton.setText("←");
        exitButton.setBackgroundColor(0x00000000); // полностью прозрачный фон
        exitButton.setTextColor(0xFFFFFFFF); // белый текст
        exitButton.setTextSize(24);
        exitButton.setPadding(32, 16, 32, 16);

        // Правильное позиционирование: левый верхний угол
        FrameLayout.LayoutParams buttonParams = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
        );
        buttonParams.gravity = Gravity.TOP | Gravity.START; // левый верхний угол
        buttonParams.setMargins(32, 32, 0, 0); // отступы от краёв
        exitButton.setLayoutParams(buttonParams);

        // Поверх видео
        exitButton.setZ(1);

        // Обработчик нажатия
        exitButton.setOnClickListener(v -> finish());


        rootLayout.addView(exitButton);
        setContentView(rootLayout);

        // Скрытие кнопки через 3 секунды и появление по тапу
        exitButton.setAlpha(1f);
        exitButton.postDelayed(() -> exitButton.setAlpha(0f), 3000);

        videoView.setOnTouchListener((v, event) -> {
            exitButton.setAlpha(1f);
            exitButton.removeCallbacks(null);
            exitButton.postDelayed(() -> exitButton.setAlpha(0f), 3000);
            return false;
        });


        String filename = getIntent().getStringExtra("filename");
        if (filename == null || filename.isEmpty()) {
            Toast.makeText(this, "Видеофайл не найден", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String videoUrl = BASE_URL + filename;
        videoView.setVideoURI(Uri.parse(videoUrl));
        videoView.setMediaController(new MediaController(this));
        videoView.setOnPreparedListener(mp -> {
            int videoWidth = mp.getVideoWidth();
            int videoHeight = mp.getVideoHeight();

            int screenWidth = getResources().getDisplayMetrics().widthPixels;
            int screenHeight = getResources().getDisplayMetrics().heightPixels;

            float videoAspectRatio = (float) videoWidth / videoHeight;
            float screenAspectRatio = (float) screenWidth / screenHeight;

            int finalWidth, finalHeight;

            if (videoAspectRatio > screenAspectRatio) {
                // Видео шире, чем экран — ограничиваем по ширине
                finalWidth = screenWidth;
                finalHeight = (int) (screenWidth / videoAspectRatio);
            } else {
                // Видео выше или квадратное — ограничиваем по высоте
                finalHeight = screenHeight;
                finalWidth = (int) (screenHeight * videoAspectRatio);
            }

            FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(finalWidth, finalHeight);
            params.gravity = Gravity.CENTER;
            videoView.setLayoutParams(params);

            videoView.setAlpha(0f);
            videoView.animate().alpha(1f).setDuration(800).start();


            videoView.start();
        });

        videoView.setOnErrorListener((mp, what, extra) -> {
            Toast.makeText(this, "Ошибка воспроизведения", Toast.LENGTH_SHORT).show();
            return true;
        });

    }
}