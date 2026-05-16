package com.pulso.game.logic;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class GameEngine {

    public enum State {
        PLAYING,
        LEVEL_COMPLETE
    }

    public State state = State.PLAYING;
    public int currentLevel;
    public float screenW, screenH;

    public Spark spark;
    public Goal goal;
    public List<Wall> walls;
    public List<PulseWave> pulses = new ArrayList<>();

    public int pulsoCount = 0;
    public int score      = 0;
    private final long levelStartMs;

    public interface GameListener {
        void onLevelComplete(int level, int score, int pulsos, int rebotes);
        void onPulseEmitted();
        void onSparkLaunched();
        void onGoalReached();
    }

    private final GameListener listener;

    public boolean showTouchHint;
    private float hintAlpha = 1f;
    private float hintTimer = 0f;

    public GameEngine(float screenW, float screenH, int level, GameListener listener) {
        this.screenW = screenW;
        this.screenH = screenH;
        this.currentLevel = level;
        this.listener = listener;
        this.levelStartMs = System.currentTimeMillis();
        this.showTouchHint = (level == 1);
        loadLevel(level);
    }

    private void loadLevel(int level) {
        LevelData data = LevelBuilder.buildLevel(level, screenW, screenH);
        spark = new Spark(data.spawnX, data.spawnY);
        goal  = new Goal(data.goalX, data.goalY);
        walls = data.walls;
        pulses.clear();
        pulsoCount = 0;
        score = 0;
    }

    public void onTap(float x, float y) {
        if (state == State.LEVEL_COMPLETE) return;
        float dx = x - spark.x;
        float dy = y - spark.y;
        if (!spark.launched && dx*dx + dy*dy < 100*100f) {
            spark.startDrag(x, y);
            return;
        }
        emitPulse(x, y);
    }

    public void onDragUpdate(float x, float y) {
        spark.updateDrag(x, y);
    }

    public void onRelease() {
        if (spark.isDragging) {
            spark.release();
            if (spark.launched && listener != null) listener.onSparkLaunched();
        }
    }

    private void emitPulse(float x, float y) {
        if (state == State.LEVEL_COMPLETE) return;
        pulses.add(new PulseWave(x, y));
        pulsoCount++;
        showTouchHint = false;
        if (listener != null) listener.onPulseEmitted();
    }

    public void update(float delta) {
        if (state == State.LEVEL_COMPLETE) {
            goal.update(delta);
            return;
        }

        if (showTouchHint) {
            hintTimer += delta;
            hintAlpha = 0.5f + 0.5f * (float) Math.sin(hintTimer * 3f);
        }

        for (Wall w : walls) w.update(delta);
        spark.update(delta, walls, screenW, screenH);
        goal.update(delta);

        Iterator<PulseWave> it = pulses.iterator();
        while (it.hasNext()) {
            PulseWave pw = it.next();
            float prevR = pw.getRadius();
            pw.update(delta);

            for (Wall w : walls) {
                float nearX = Math.max(w.x, Math.min(pw.originX, w.x + w.width));
                float nearY = Math.max(w.y, Math.min(pw.originY, w.y + w.height));
                float dist = (float) Math.sqrt(
                        (pw.originX - nearX) * (pw.originX - nearX) +
                        (pw.originY - nearY) * (pw.originY - nearY)
                );
                if (pw.justReached(dist, prevR)) {
                    w.reveal();
                }
            }

            float gDist = (float) Math.sqrt(
                    (pw.originX - goal.x)*(pw.originX - goal.x) +
                    (pw.originY - goal.y)*(pw.originY - goal.y)
            );
            if (pw.justReached(gDist, prevR)) {
                goal.reveal();
            }

            if (!pw.isActive()) it.remove();
        }

        if (spark.launched && goal.checkCollision(spark)) {
            completeLevel();
        }
    }

    private void completeLevel() {
        state = State.LEVEL_COMPLETE;
        goal.triggerExplosion();
        long elapsed = System.currentTimeMillis() - levelStartMs;
        int base = 10000;
        int pulsosPenalty = pulsoCount * 150;
        int timePenalty   = (int) (elapsed / 1000) * 20;
        int bouncePenalty = spark.bounceCount * 10;
        score = Math.max(100, base - pulsosPenalty - timePenalty + bouncePenalty * 5);
        if (listener != null) {
            listener.onGoalReached();
            listener.onLevelComplete(currentLevel, score, pulsoCount, spark.bounceCount);
        }
    }

    public float getHintAlpha() { return hintAlpha; }
}
