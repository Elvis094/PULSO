package com.pulso.game.game;

/**
 * Onda de sonar que se expande desde el punto de toque.
 * Cuando su radio toca una pared, la ilumina.
 */
public class PulseWave {

    public float originX, originY;
    public float radius;
    public float alpha;

    private static final float EXPAND_SPEED = 600f; // pixels/segundo
    private static final float MAX_RADIUS   = 1200f;
    private static final float FADE_START   = 0.6f;  // empieza a desaparecer al 60%

    private boolean active;

    public PulseWave(float x, float y) {
        this.originX = x;
        this.originY  = y;
        this.radius   = 0f;
        this.alpha    = 1f;
        this.active   = true;
    }

    public void update(float delta) {
        if (!active) return;

        radius += EXPAND_SPEED * delta;

        float progress = radius / MAX_RADIUS;
        if (progress >= FADE_START) {
            alpha = 1f - ((progress - FADE_START) / (1f - FADE_START));
        } else {
            alpha = 1f;
        }

        if (radius >= MAX_RADIUS) {
            active = false;
            alpha = 0f;
        }
    }

    /** ¿El frente de la onda acaba de cruzar la distancia dada? */
    public boolean justReached(float distance, float prevRadius) {
        return prevRadius < distance && radius >= distance;
    }

    public boolean isActive() { return active; }
    public float  getRadius() { return radius; }
    public float  getAlpha()  { return alpha;  }
}
