package com.example.charlie;

import android.os.Bundle;
import android.view.animation.Animation;
import android.view.animation.LinearInterpolator;
import android.view.animation.RotateAnimation;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Random;

public class MainActivity extends AppCompatActivity {

    private ImageView pencil;
    private TextView resultText;
    private Button restartBtn;

    private Random random = new Random();
    private float currentRotation = 0f;
    private final float INITIAL_PENCIL_ROTATION = 45f; // matches XML

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        pencil = findViewById(R.id.pencil);
        resultText = findViewById(R.id.resultText);
        restartBtn = findViewById(R.id.restartBtn);

        // Apply horror-themed color to button
        restartBtn.setBackgroundColor(0xFF8B0000); // dark red
        restartBtn.setTextColor(0xFFFFFFFF); // white
        restartBtn.setTextSize(18f);

        // Restart button: spin pencil and show result
        restartBtn.setOnClickListener(v -> resetGameWithAnimation());
    }

    // Show YES/NO based on pencil orientation
    private void showResult() {
        // Add the pencil's initial rotation offset
        float angle = (currentRotation + INITIAL_PENCIL_ROTATION) % 360; // fix alignment

        String result;

        // Top-left & bottom-right => YES
        // Top-right & bottom-left => NO
        if ((angle >= 45 && angle < 135) || (angle >= 225 && angle < 315)) {
            result = "YES";
        } else {
            result = "NO";
        }

        resultText.clearAnimation();
        resultText.setText(result);
        resultText.setAlpha(1f);
        resultText.setScaleX(0f);
        resultText.setScaleY(0f);

        // Pop animation
        resultText.animate()
                .scaleX(1.5f)
                .scaleY(1.5f)
                .setDuration(300)
                .withEndAction(() -> resultText.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(200)
                        .start())
                .start();

        // Fade out after 2 seconds
        resultText.postDelayed(() -> resultText.animate().alpha(0f).setDuration(500).start(), 2000);
    }

    // Restart button: pencil pops from center and spins slowly
    private void resetGameWithAnimation() {
        resultText.setText("");
        resultText.setAlpha(0f);

        // Reset pencil to center
        pencil.setRotation(0f);
        currentRotation = 0f;

        // Pop up animation
        pencil.setScaleX(0f);
        pencil.setScaleY(0f);
        pencil.animate()
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(300)
                .withEndAction(() -> {
                    // Slow spin after pop
                    float toRotation = 720 + random.nextInt(360); // spin randomly
                    RotateAnimation rotate = new RotateAnimation(
                            0f,
                            toRotation,
                            Animation.RELATIVE_TO_SELF, 0.5f,
                            Animation.RELATIVE_TO_SELF, 0.5f
                    );
                    rotate.setDuration(2000);
                    rotate.setFillAfter(true);
                    rotate.setInterpolator(new LinearInterpolator());
                    pencil.startAnimation(rotate);

                    currentRotation = toRotation % 360;

                    // Show result after animation ends
                    pencil.postDelayed(this::showResult, 2000);
                })
                .start();
    }
}