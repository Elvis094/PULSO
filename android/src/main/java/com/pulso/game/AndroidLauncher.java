package com.pulso.game;

import android.content.Intent;
import android.os.Bundle;

import com.badlogic.gdx.backends.android.AndroidApplication;
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration;
import com.pulso.game.activities.ScoreActivity;
import com.pulso.game.database.ScoreEntity;
import com.pulso.game.database.ScoreRepository;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AndroidLauncher extends AndroidApplication implements PulsoGame.ExternalInterface {

    private ScoreRepository repo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AndroidApplicationConfiguration config = new AndroidApplicationConfiguration();
        config.useImmersiveMode = true;

        repo = new ScoreRepository(this);
        int level = getIntent().getIntExtra("level", 1);

        initialize(new PulsoGame(this, level), config);
    }

    @Override
    public void onLevelComplete(int level, int score, int pulsos, int rebotes) {
        String fecha = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                .format(new Date());
        ScoreEntity entity = new ScoreEntity(level, score, pulsos, rebotes,
                System.currentTimeMillis(), fecha);
        repo.saveScore(entity);

        Intent i = new Intent(this, ScoreActivity.class);
        i.putExtra("justCompleted", true);
        i.putExtra("level", level);
        i.putExtra("score", score);
        i.putExtra("pulsos", pulsos);
        i.putExtra("rebotes", rebotes);
        startActivity(i);
        finish();
    }

    @Override
    public void onExit() {
        finish();
    }
}
