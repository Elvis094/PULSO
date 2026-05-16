package com.pulso.game.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.pulso.game.R;
import com.pulso.game.database.ScoreRepository;

public class MenuActivity extends AppCompatActivity {

    private TextView tvHighScore;
    private ScoreRepository repo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN
        );
        setContentView(R.layout.activity_menu);

        repo = new ScoreRepository(this);
        tvHighScore = findViewById(R.id.tv_high_score);

        // Botones de nivel
        findViewById(R.id.btn_level1).setOnClickListener(v -> startLevel(1));
        findViewById(R.id.btn_level2).setOnClickListener(v -> startLevel(2));
        findViewById(R.id.btn_level3).setOnClickListener(v -> startLevel(3));
        findViewById(R.id.btn_level4).setOnClickListener(v -> startLevel(4));

        // Botón de scores
        findViewById(R.id.btn_scores).setOnClickListener(v -> startActivity(new Intent(this, ScoreActivity.class)));

        loadHighScore();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadHighScore();
    }

    private void loadHighScore() {
        repo.getHighScore(hs -> {
            String txt = hs > 0 ? "HIGH SCORE  " + hs : "HIGH SCORE  ---";
            tvHighScore.setText(txt);
        });
    }

    private void startLevel(int level) {
        Intent i = new Intent(this, com.pulso.game.AndroidLauncher.class);
        i.putExtra("level", level);
        startActivity(i);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }
}
