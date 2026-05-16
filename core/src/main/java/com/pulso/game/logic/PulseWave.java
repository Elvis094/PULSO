package com.pulso.game.logic;

public class PulseWave {

    public float originX, originY;
    private float radius = 0f;
    private float alpha = 1f;
    private boolean active = true;

    private static final float SPEED = 450f;
    private static final float MAX_RADIUS = 750f;

    public PulseWave(float x, float y) {
        this.originX = x;
        this.originY = y;
    }

    public void update(float delta) {
        if (!active) return;
        radius += SPEED * delta;
        alpha = 1f - (radius / MAX_RADIUS);
        if (radius > MAX_RADIUS) {
            active = false;
            alpha = 0f;
        }
    }

    public boolean justReached(float distance, float prevRadius) {
        return distance <= radius && distance > prevRadius;
    }

    public float getRadius() { return radius; }
    public float getAlpha()  { return alpha; }
    public boolean isActive() { return active; }
}
