package com.pulso.game.game;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;

/**
 * Vista del juego — renderiza todo sobre fondo negro usando Canvas.
 * Implementa SurfaceView para dibujar desde un hilo separado.
 */
public class GameView extends SurfaceView implements SurfaceHolder.Callback {

    // ----------------------------------------------------------------
    // Paints
    // ----------------------------------------------------------------
    private final Paint pSonarRing  = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pWallNormal = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pWallCrystal= new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pWallPendulum= new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pSparkCore  = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pSparkGlow  = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pGoal       = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pGoalGlow   = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pSlingLine  = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pHint       = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pExplosion  = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pImpact     = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pScore      = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pDarkMatter = new Paint(Paint.ANTI_ALIAS_FLAG);

    // ----------------------------------------------------------------
    // Game loop thread
    // ----------------------------------------------------------------
    private GameThread thread;
    private GameEngine engine;

    private float screenW, screenH;
    private final int levelNumber;

    // Listener hacia la Activity
    public interface ViewListener {
        void onLevelComplete(int level, int score, int pulsos, int rebotes);
    }
    private ViewListener viewListener;

    public GameView(Context context) {
        super(context);
        this.levelNumber = 1;
        init();
    }

    public GameView(Context context, android.util.AttributeSet attrs) {
        super(context, attrs);
        this.levelNumber = 1;
        init();
    }

    public GameView(Context context, int level) {
        super(context);
        this.levelNumber = level;
        init();
    }

    private void init() {
        getHolder().addCallback(this);
        setFocusable(true);
        initPaints();
    }

    public void setViewListener(ViewListener l) { this.viewListener = l; }

    private void initPaints() {
        // Sonar ring
        pSonarRing.setStyle(Paint.Style.STROKE);
        pSonarRing.setStrokeWidth(2.5f);
        pSonarRing.setColor(Color.WHITE);

        // Walls
        pWallNormal.setStyle(Paint.Style.FILL_AND_STROKE);
        pWallNormal.setStrokeWidth(1.5f);
        pWallNormal.setColor(Color.WHITE);

        pWallCrystal.setStyle(Paint.Style.FILL_AND_STROKE);
        pWallCrystal.setStrokeWidth(1.5f);
        pWallCrystal.setColor(Color.CYAN);

        pWallPendulum.setStyle(Paint.Style.FILL_AND_STROKE);
        pWallPendulum.setStrokeWidth(1.5f);
        pWallPendulum.setColor(0xFFFFAA00);

        pDarkMatter.setStyle(Paint.Style.FILL);
        pDarkMatter.setColor(Color.BLACK); // invisible, solo colisión

        // Spark
        pSparkCore.setStyle(Paint.Style.FILL);
        pSparkCore.setColor(Color.WHITE);

        pSparkGlow.setStyle(Paint.Style.FILL);
        // Glow se actualiza con gradient en onDraw

        // Goal
        pGoal.setStyle(Paint.Style.FILL);
        pGoal.setColor(Color.WHITE);

        pGoalGlow.setStyle(Paint.Style.FILL);

        // Slingshot line
        pSlingLine.setStyle(Paint.Style.STROKE);
        pSlingLine.setStrokeWidth(2f);
        pSlingLine.setColor(Color.argb(150, 255, 255, 255));
        pSlingLine.setPathEffect(new android.graphics.DashPathEffect(new float[]{15f, 10f}, 0));

        // Hint text
        pHint.setColor(Color.WHITE);
        pHint.setTextAlign(Paint.Align.CENTER);
        pHint.setLetterSpacing(0.3f);

        // Explosion
        pExplosion.setStyle(Paint.Style.STROKE);
        pExplosion.setStrokeWidth(3f);
        pExplosion.setColor(Color.WHITE);

        // Impact flash
        pImpact.setStyle(Paint.Style.FILL);
        pImpact.setColor(Color.WHITE);

        // Score HUD
        pScore.setColor(Color.argb(180, 255, 255, 255));
        pScore.setTextAlign(Paint.Align.RIGHT);
    }

    // ----------------------------------------------------------------
    // SurfaceHolder.Callback
    // ----------------------------------------------------------------

    @Override
    public void surfaceCreated(SurfaceHolder holder) {
        screenW = getWidth();
        screenH = getHeight();

        pHint.setTextSize(screenW * 0.08f);
        pScore.setTextSize(screenW * 0.04f);

        engine = new GameEngine(screenW, screenH, levelNumber, new GameEngine.GameListener() {
            @Override
            public void onLevelComplete(int level, int score, int pulsos, int rebotes) {
                if (viewListener != null) {
                    postDelayed(() -> viewListener.onLevelComplete(level, score, pulsos, rebotes), 2000);
                }
            }
            @Override public void onPulseEmitted() {}
            @Override public void onSparkLaunched() {}
            @Override public void onGoalReached() {}
        });

        thread = new GameThread(holder, this);
        thread.setRunning(true);
        thread.start();
    }

    @Override
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {}

    @Override
    public void surfaceDestroyed(SurfaceHolder holder) {
        if (thread != null) {
            thread.setRunning(false);
            try { thread.join(); } catch (InterruptedException ignored) {}
        }
    }

    // ----------------------------------------------------------------
    // Touch input
    // ----------------------------------------------------------------

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (engine == null) return true;
        float ex = event.getX();
        float ey = event.getY();
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                performClick();
                engine.onTap(ex, ey);
                break;
            case MotionEvent.ACTION_MOVE:
                engine.onDragUpdate(ex, ey);
                break;
            case MotionEvent.ACTION_UP:
                engine.onRelease();
                break;
        }
        return true;
    }

    @Override
    public boolean performClick() {
        super.performClick();
        return true;
    }

    // ----------------------------------------------------------------
    // Update & Draw (llamado desde GameThread)
    // ----------------------------------------------------------------

    public void update(float delta) {
        if (engine != null) engine.update(delta);
    }

    public void render(Canvas canvas) {
        if (engine == null || canvas == null) return;

        // Fondo negro total
        canvas.drawColor(Color.BLACK);

        GameEngine eng = engine;

        // --- Paredes ---
        for (Wall w : eng.walls) {
            float alpha = w.getAlpha();
            float impact = w.getImpactAlpha();

            if (w.type == Wall.Type.DARK_MATTER) {
                // Dibuja un contorno rojo muy tenue como pista sutil
                if (alpha > 0) {
                    pDarkMatter.setColor(Color.argb((int)(alpha*80), 150, 0, 0));
                    canvas.drawRect(w.getRect(), pDarkMatter);
                }
                continue;
            }

            if (alpha <= 0.01f && impact <= 0.01f) continue;

            float finalAlpha = Math.max(alpha, impact);
            int a = (int)(finalAlpha * 255f);
            android.graphics.RectF rect = w.getRect();

            if (w.type == Wall.Type.CRYSTAL) {
                pWallCrystal.setAlpha(a);
                // Glow extra en cristal
                if (impact > 0.1f) {
                    pWallCrystal.setAlpha((int)(impact*200));
                    canvas.drawRect(rect.left-4, rect.top-4, rect.right+4, rect.bottom+4, pWallCrystal);
                    pWallCrystal.setAlpha(a);
                }
                canvas.drawRect(rect, pWallCrystal);
            } else if (w.type == Wall.Type.PENDULUM) {
                pWallPendulum.setAlpha(a);
                canvas.drawRect(rect, pWallPendulum);
            } else {
                pWallNormal.setAlpha(a);
                if (impact > 0.1f) {
                    pImpact.setAlpha((int)(impact * 120));
                    canvas.drawRect(rect.left-3, rect.top-3, rect.right+3, rect.bottom+3, pImpact);
                }
                canvas.drawRect(rect, pWallNormal);
            }
        }

        // --- Meta (Goal) ---
        Goal g = eng.goal;
        g.update(0f); // ya actualizado en engine, solo renderizamos
        float goalA = g.getDisplayAlpha();
        float gs    = g.pulseScale;
        float gr    = g.radius * gs;

        if (goalA > 0.01f) {
            // Glow
            RadialGradient goalGrad = new RadialGradient(
                    g.x, g.y, gr * 3f,
                    new int[]{Color.argb((int)(goalA*180), 255, 230, 100),
                              Color.argb(0, 255, 230, 100)},
                    null, Shader.TileMode.CLAMP
            );
            pGoalGlow.setShader(goalGrad);
            canvas.drawCircle(g.x, g.y, gr * 3f, pGoalGlow);
            pGoalGlow.setShader(null);

            pGoal.setAlpha((int)(goalA * 255f));
            canvas.drawCircle(g.x, g.y, gr, pGoal);
        }

        // Explosión al completar nivel
        if (g.exploding && g.explosionAlpha > 0) {
            pExplosion.setAlpha((int)(g.explosionAlpha * 255));
            canvas.drawCircle(g.x, g.y, g.explosionRadius, pExplosion);
            // Aro secundario
            pExplosion.setAlpha((int)(g.explosionAlpha * 150));
            canvas.drawCircle(g.x, g.y, g.explosionRadius * 0.6f, pExplosion);
        }

        // --- Chispa (Spark) ---
        Spark sp = eng.spark;

        // Estela
        int ti = 0;
        for (Spark.TrailPoint tp : sp.trail) {
            if (tp.alpha <= 0) break;
            float r = sp.radius * (1f - (float)ti / sp.trail.size()) * 0.6f;
            pSparkCore.setAlpha((int)(tp.alpha * 80f));
            canvas.drawCircle(tp.x, tp.y, r, pSparkCore);
            ti++;
        }

        // Glow de la chispa
        RadialGradient sparkGrad = new RadialGradient(
                sp.x, sp.y, sp.radius * 4f,
                new int[]{Color.argb(180, 255, 255, 255),
                          Color.argb(0, 255, 255, 255)},
                null, Shader.TileMode.CLAMP
        );
        pSparkGlow.setShader(sparkGrad);
        canvas.drawCircle(sp.x, sp.y, sp.radius * 4f, pSparkGlow);
        pSparkGlow.setShader(null);

        pSparkCore.setAlpha(255);
        canvas.drawCircle(sp.x, sp.y, sp.radius, pSparkCore);

        // Línea de slingshot
        if (sp.isDragging) {
            canvas.drawLine(sp.x, sp.y, sp.dragCurrentX, sp.dragCurrentY, pSlingLine);
            // Puntero destino
            float tx = 2*sp.x - sp.dragCurrentX;
            float ty = 2*sp.y - sp.dragCurrentY;
            pSlingLine.setAlpha(200);
            canvas.drawLine(sp.x, sp.y, tx, ty, pSlingLine);
            pSlingLine.setAlpha(150);
        }

        // --- Pulsos de sonar ---
        for (PulseWave pw : eng.pulses) {
            if (!pw.isActive()) continue;
            pSonarRing.setAlpha((int)(pw.getAlpha() * 255f));
            canvas.drawCircle(pw.originX, pw.originY, pw.getRadius(), pSonarRing);
            // Aro interior más tenue
            if (pw.getRadius() > 40f) {
                pSonarRing.setAlpha((int)(pw.getAlpha() * 80f));
                canvas.drawCircle(pw.originX, pw.originY, pw.getRadius() * 0.85f, pSonarRing);
                pSonarRing.setAlpha((int)(pw.getAlpha() * 255f));
            }
        }

        // --- HUD minimalista ---
        pScore.setAlpha(180);
        canvas.drawText("PULSOS  " + eng.pulsoCount, screenW - 24f, 60f, pScore);
        canvas.drawText("NIVEL  " + eng.currentLevel, screenW - 24f, 100f, pScore);
        if (eng.score > 0) {
            canvas.drawText("SCORE  " + eng.score, screenW - 24f, 140f, pScore);
        }

        // --- Hint "TOCA" (nivel 1) ---
        if (eng.showTouchHint) {
            pHint.setAlpha((int)(eng.getHintAlpha() * 220f));
            canvas.drawText("TOCA", screenW / 2f, screenH / 2f, pHint);
        }

        // --- Mensaje de nivel completo ---
        if (eng.state == GameEngine.State.LEVEL_COMPLETE) {
            pHint.setAlpha(200);
            pHint.setTextSize(screenW * 0.07f);
            canvas.drawText("NIVEL COMPLETADO", screenW/2f, screenH/2f - 40f, pHint);
            pHint.setTextSize(screenW * 0.04f);
            canvas.drawText("SCORE  " + eng.score, screenW/2f, screenH/2f + 20f, pHint);
            pHint.setTextSize(screenW * 0.08f);
        }
    }

    // ----------------------------------------------------------------
    // Game Thread
    // ----------------------------------------------------------------

    private static class GameThread extends Thread {
        private final SurfaceHolder holder;
        private final GameView view;
        private volatile boolean running = false;
        private long lastTime = System.nanoTime();

        GameThread(SurfaceHolder holder, GameView view) {
            this.holder = holder;
            this.view = view;
            setName("PulsoGameThread");
        }

        void setRunning(boolean r) { running = r; }

        @Override
        public void run() {
            while (running) {
                long now = System.nanoTime();
                float delta = (now - lastTime) / 1_000_000_000f;
                lastTime = now;
                if (delta > 0.05f) delta = 0.05f; // cap a 20fps mínimo

                view.update(delta);

                Canvas canvas = null;
                try {
                    canvas = holder.lockCanvas();
                    if (canvas != null) {
                        synchronized (holder) {
                            view.render(canvas);
                        }
                    }
                } finally {
                    if (canvas != null) holder.unlockCanvasAndPost(canvas);
                }

                // Target 60 fps
                long frameMs = (System.nanoTime() - now) / 1_000_000;
                long sleep = 16 - frameMs;
                if (sleep > 0) {
                    try { Thread.sleep(sleep); } catch (InterruptedException ignored) {}
                }
            }
        }
    }
}
