package com.pulso.game.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;

import androidx.appcompat.app.AppCompatActivity;

import com.pulso.game.database.ScoreEntity;
import com.pulso.game.database.ScoreRepository;
import com.pulso.game.game.GameView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class GameActivity extends AppCompatActivity implements GameView.ViewListener {

    private GameView gameView;
    private ScoreRepository repo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Pantalla completa inmersiva
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN
        );
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY |
                View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
                View.SYSTEM_UI_FLAG_FULLSCREEN
        );

        int currentLevel = getIntent().getIntExtra("level", 1);
        repo = new ScoreRepository(this);

        gameView = new GameView(this, currentLevel);
        gameView.setViewListener(this);

        FrameLayout container = new FrameLayout(this);
        container.addView(gameView);
        setContentView(container);
    }

    @Override
    public void onLevelComplete(int level, int score, int pulsos, int rebotes) {
        // Guardar en base de datos
        String fecha = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                .format(new Date());
        ScoreEntity entity = new ScoreEntity(level, score, pulsos, rebotes,
                System.currentTimeMillis(), fecha);
        repo.saveScore(entity);

        // Ir a pantalla de resultado
        runOnUiThread(() -> {
            Intent i = new Intent(GameActivity.this, ScoreActivity.class);
            i.putExtra("justCompleted", true);
            i.putExtra("level", level);
            i.putExtra("score", score);
            i.putExtra("pulsos", pulsos);
            i.putExtra("rebotes", rebotes);
            startActivity(i);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        });
    }

    @Override
    protected void onPause() {
        super.onPause();
        // El thread se detiene en surfaceDestroyed automáticamente
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }
}
