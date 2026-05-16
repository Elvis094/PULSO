package com.pulso.game.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.pulso.game.PulsoGame;
import com.pulso.game.logic.GameEngine;
import com.pulso.game.logic.PulseWave;
import com.pulso.game.logic.Spark;
import com.pulso.game.logic.Wall;

public class GameScreen implements Screen {

    private final PulsoGame game;
    private final GameEngine engine;
    private final ShapeRenderer shapeRenderer;
    private final OrthographicCamera camera;
    private final SpriteBatch batch;
    private final BitmapFont font;

    private final float screenW, screenH;

    public GameScreen(PulsoGame game, int level) {
        this.game = game;
        this.screenW = Gdx.graphics.getWidth();
        this.screenH = Gdx.graphics.getHeight();

        this.camera = new OrthographicCamera(screenW, screenH);
        this.camera.position.set(screenW / 2f, screenH / 2f, 0);
        this.camera.update();

        this.shapeRenderer = new ShapeRenderer();
        this.batch = new SpriteBatch();
        this.font = new BitmapFont();
        this.font.getData().setScale(2.5f);
        this.font.setColor(Color.WHITE);

        this.engine = new GameEngine(screenW, screenH, level, new GameEngine.GameListener() {
            @Override
            public void onLevelComplete(int level, int score, int pulsos, int rebotes) {
                Gdx.app.postRunnable(() -> {
                    try { Thread.sleep(2000); } catch (InterruptedException ignored) {}
                    game.getExternalInterface().onLevelComplete(level, score, pulsos, rebotes);
                });
            }
            @Override public void onPulseEmitted() {}
            @Override public void onSparkLaunched() {}
            @Override public void onGoalReached() {}
        });

        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                engine.onTap(screenX, screenH - screenY);
                return true;
            }

            @Override
            public boolean touchDragged(int screenX, int screenY, int pointer) {
                engine.onDragUpdate(screenX, screenH - screenY);
                return true;
            }

            @Override
            public boolean touchUp(int screenX, int screenY, int pointer, int button) {
                engine.onRelease();
                return true;
            }
        });
    }

    @Override
    public void render(float delta) {
        engine.update(delta);

        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        // Paredes
        for (Wall w : engine.walls) {
            float alpha = Math.max(w.alpha, w.impactAlpha);
            if (w.type == Wall.Type.DARK_MATTER) {
                if (w.alpha > 0) {
                    shapeRenderer.setColor(0.6f, 0, 0, w.alpha * 0.3f);
                    shapeRenderer.rect(w.x, w.y, w.width, w.height);
                }
            } else if (alpha > 0.01f) {
                if (w.type == Wall.Type.CRYSTAL) shapeRenderer.setColor(0, 1, 1, alpha);
                else if (w.type == Wall.Type.PENDULUM) shapeRenderer.setColor(1, 0.6f, 0, alpha);
                else shapeRenderer.setColor(1, 1, 1, alpha);
                shapeRenderer.rect(w.x, w.y, w.width, w.height);
            }
        }

        // Goal
        if (engine.goal.displayAlpha > 0.01f) {
            shapeRenderer.setColor(1, 0.9f, 0.4f, engine.goal.displayAlpha);
            shapeRenderer.circle(engine.goal.x, engine.goal.y, engine.goal.radius * engine.goal.pulseScale);
        }

        // Spark & Trail
        for (Spark.TrailPoint tp : engine.spark.trail) {
            shapeRenderer.setColor(1, 1, 1, tp.alpha * 0.3f);
            shapeRenderer.circle(tp.x, tp.y, engine.spark.radius * 0.6f);
        }
        shapeRenderer.setColor(Color.WHITE);
        shapeRenderer.circle(engine.spark.x, engine.spark.y, engine.spark.radius);

        shapeRenderer.end();

        // Lines & Pulses
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        Gdx.gl.glEnable(GL20.GL_BLEND);

        if (engine.spark.isDragging) {
            shapeRenderer.setColor(1, 1, 1, 0.6f);
            shapeRenderer.line(engine.spark.x, engine.spark.y, engine.spark.dragCurrent.x, engine.spark.dragCurrent.y);
            float tx = 2 * engine.spark.x - engine.spark.dragCurrent.x;
            float ty = 2 * engine.spark.y - engine.spark.dragCurrent.y;
            shapeRenderer.line(engine.spark.x, engine.spark.y, tx, ty);
        }

        for (PulseWave pw : engine.pulses) {
            shapeRenderer.setColor(1, 1, 1, pw.getAlpha());
            shapeRenderer.circle(pw.originX, pw.originY, pw.getRadius());
        }

        if (engine.goal.exploding) {
            shapeRenderer.setColor(1, 1, 1, engine.goal.explosionAlpha);
            shapeRenderer.circle(engine.goal.x, engine.goal.y, engine.goal.explosionRadius);
        }

        shapeRenderer.end();

        // UI
        batch.begin();
        font.draw(batch, "PULSOS: " + engine.pulsoCount, 20, screenH - 20);
        font.draw(batch, "NIVEL: " + engine.currentLevel, 20, screenH - 60);
        if (engine.showTouchHint) {
            font.draw(batch, "TOCA PARA EXPLORAR", screenW/2f - 150, screenH/2f);
        }
        if (engine.state == GameEngine.State.LEVEL_COMPLETE) {
            font.draw(batch, "NIVEL COMPLETADO", screenW/2f - 150, screenH/2f + 50);
            font.draw(batch, "SCORE: " + engine.score, screenW/2f - 100, screenH/2f - 20);
        }
        batch.end();
    }

    @Override public void show() {}
    @Override public void resize(int width, int height) {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
    @Override public void dispose() {
        shapeRenderer.dispose();
        batch.dispose();
        font.dispose();
    }
}
