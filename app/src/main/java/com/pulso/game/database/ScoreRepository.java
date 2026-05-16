package com.pulso.game.database;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ScoreRepository {

    private final ScoreDao dao;
    private final ExecutorService executor;
    private final Handler mainHandler;

    public interface Callback<T> {
        void onResult(T result);
    }

    public ScoreRepository(Context context) {
        dao = PulsoDatabase.getInstance(context).scoreDao();
        executor = Executors.newSingleThreadExecutor();
        mainHandler = new Handler(Looper.getMainLooper());
    }

    public void saveScore(ScoreEntity score) {
        executor.execute(() -> dao.insertScore(score));
    }

    public void getTopScores(Callback<List<ScoreEntity>> callback) {
        executor.execute(() -> {
            List<ScoreEntity> scores = dao.getTopScores();
            mainHandler.post(() -> callback.onResult(scores));
        });
    }

    public void getHighScore(Callback<Integer> callback) {
        executor.execute(() -> {
            int hs = dao.getHighScore();
            mainHandler.post(() -> callback.onResult(hs));
        });
    }
}
