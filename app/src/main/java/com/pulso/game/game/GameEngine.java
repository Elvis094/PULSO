package com.pulso.game.game;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Motor del juego: coordina la chispa, el sonar, las paredes y la meta.
 * No depende de Android — solo lógica pura, fácil de testear.
 */
public class GameEngine {

    public enum State {
        PLAYING,
        LEVEL_COMPLETE
    }

    // --- Estado ---
    public State state = State.PLAYING;
    public int currentLevel;
    public float screenW, screenH;

    // --- Objetos del mundo ---
    public Spark spark;
    public Goal goal;
    public List<Wall> walls;
    public List<PulseWave> pulses = new ArrayList<>();

    // --- Estadísticas ---
    public int pulsoCount = 0;
    public int score      = 0;
    private final long levelStartMs;

    // --- Callbacks ---
    public interface GameListener {
        void onLevelComplete(int level, int score, int pulsos, int rebotes);
        void onPulseEmitted();
        void onSparkLaunched();
        void onGoalReached();
    }

    private final GameListener listener;

    // Tutoría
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

    // ----------------------------------------------------------------
    // Entrada del jugador
    // ----------------------------------------------------------------

    /** El jugador toca la pantalla — emite un pulso de sonar */
    public void onTap(float x, float y) {
        if (state == State.LEVEL_COMPLETE) return;

        // Si toca cerca de la chispa y no está lanzada, inicia drag
        float dx = x - spark.x;
        float dy = y - spark.y;
        if (!spark.launched && dx*dx + dy*dy < 80*80f) {
            spark.startDrag(x, y);
            return;
        }

        // Si no, emite sonar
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

    // ----------------------------------------------------------------
    // Loop principal
    // ----------------------------------------------------------------

    public void update(float delta) {
        if (state == State.LEVEL_COMPLETE) {
            goal.update(delta);
            return;
        }

        // Hint fade
        if (showTouchHint) {
            hintTimer += delta;
            hintAlpha = 0.5f + 0.5f * (float) Math.sin(hintTimer * 3f);
        }

        // Paredes
        for (Wall w : walls) w.update(delta);

        // Chispa
        spark.update(delta, walls, screenW, screenH);

        // Meta
        goal.update(delta);

        // Pulsos de sonar — detectar colisiones con paredes y meta
        Iterator<PulseWave> it = pulses.iterator();
        while (it.hasNext()) {
            PulseWave pw = it.next();
            float prevR = pw.getRadius();
            pw.update(delta);

            // Revela paredes que toca la onda
            for (Wall w : walls) {
                // Calcula distancia del centro del sonar a la pared más cercana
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

            // Revela la meta
            float gDist = (float) Math.sqrt(
                    (pw.originX - goal.x)*(pw.originX - goal.x) +
                    (pw.originY - goal.y)*(pw.originY - goal.y)
            );
            if (pw.justReached(gDist, prevR)) {
                goal.reveal();
            }

            if (!pw.isActive()) it.remove();
        }

        // ¿La chispa llegó a la meta?
        if (spark.launched && goal.checkCollision(spark)) {
            completeLvel();
        }
    }

    private void completeLvel() {
        state = State.LEVEL_COMPLETE;
        goal.triggerExplosion();

        long elapsed = System.currentTimeMillis() - levelStartMs;
        // Puntuación: base menos penalizaciones por pulsos y tiempo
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
