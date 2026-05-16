package com.pulso.game.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.pulso.game.R;
import com.pulso.game.database.ScoreEntity;
import com.pulso.game.database.ScoreRepository;

import java.util.List;

public class ScoreActivity extends AppCompatActivity {

    private LinearLayout listContainer;
    private TextView tvEmpty;
    private ScoreRepository repo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN
        );
        setContentView(R.layout.activity_score);

        repo = new ScoreRepository(this);
        listContainer   = findViewById(R.id.score_list);
        TextView tvJustCompleted = findViewById(R.id.tv_just_completed);
        tvEmpty         = findViewById(R.id.tv_empty);

        // ¿Venimos de completar un nivel?
        boolean justCompleted = getIntent().getBooleanExtra("justCompleted", false);
        if (justCompleted) {
            int level   = getIntent().getIntExtra("level", 1);
            int score   = getIntent().getIntExtra("score", 0);
            int pulsos  = getIntent().getIntExtra("pulsos", 0);
            int rebotes = getIntent().getIntExtra("rebotes", 0);
            String msg = getString(R.string.level_completed_format, level, score, pulsos, rebotes);
            tvJustCompleted.setText(msg);
            tvJustCompleted.setVisibility(android.view.View.VISIBLE);
        }

        // Botones
        findViewById(R.id.btn_menu).setOnClickListener(v -> {
            startActivity(new Intent(this, MenuActivity.class));
            finishAffinity();
        });

        // Cargar tabla de scores
        loadScores();
    }

    private void loadScores() {
        repo.getTopScores(scores -> {
            listContainer.removeAllViews();
            if (scores.isEmpty()) {
                tvEmpty.setVisibility(android.view.View.VISIBLE);
                return;
            }
            tvEmpty.setVisibility(android.view.View.GONE);

            for (int i = 0; i < scores.size(); i++) {
                ScoreEntity s = scores.get(i);
                TextView row = new TextView(this);
                row.setTextColor(0xCCFFFFFF);
                row.setTextSize(14f);
                row.setTypeface(android.graphics.Typeface.MONOSPACE);
                row.setPadding(0, 12, 0, 12);

                String pos = String.format(java.util.Locale.getDefault(), "%-3d", i+1);
                String lvl = "NV" + s.level;
                String sc  = String.format(java.util.Locale.getDefault(), "%-7d", s.score);
                String pl  = "P:" + s.pulsos;
                String rb  = "R:" + s.rebotes;
                row.setText(pos + "  " + lvl + "  " + sc + "  " + pl + "  " + rb + "  " + s.fecha);

                // Separador
                android.view.View sep = new android.view.View(this);
                sep.setBackgroundColor(0x22FFFFFF);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, 1);
                sep.setLayoutParams(lp);

                listContainer.addView(row);
                listContainer.addView(sep);
            }
        });
    }
}
