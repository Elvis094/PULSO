package com.pulso.game.activities;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.pulso.game.R;

public class SplashActivity extends AppCompatActivity {

    private View rootView;
    private TextView tvTitle, tvSubtitle, tvTap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Pantalla completa
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN
        );

        setContentView(R.layout.activity_splash);

        rootView   = findViewById(R.id.splash_root);
        tvTitle    = findViewById(R.id.tv_title);
        tvSubtitle = findViewById(R.id.tv_subtitle);
        tvTap      = findViewById(R.id.tv_tap);

        // Animación de entrada
        tvTitle.setAlpha(0f);
        tvSubtitle.setAlpha(0f);
        tvTap.setAlpha(0f);

        tvTitle.animate().alpha(1f).setDuration(1500).setStartDelay(300).start();
        tvSubtitle.animate().alpha(0.7f).setDuration(1200).setStartDelay(1000).start();

        // Pulso del "TAP TO START"
        animateTap();

        rootView.setOnClickListener(v -> goToMenu());
    }

    private void animateTap() {
        tvTap.setAlpha(0f);
        ObjectAnimator anim = ObjectAnimator.ofFloat(tvTap, View.ALPHA, 0f, 1f);
        anim.setDuration(800);
        anim.setStartDelay(2000);
        anim.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                // Parpadeo continuo
                tvTap.animate()
                        .alpha(0.2f)
                        .setDuration(700)
                        .withEndAction(() -> tvTap.animate()
                                .alpha(1f)
                                .setDuration(700)
                                .withEndAction(() -> animateTap())
                                .start())
                        .start();
            }
        });
        anim.start();
    }

    private void goToMenu() {
        startActivity(new Intent(this, MenuActivity.class));
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }
}
