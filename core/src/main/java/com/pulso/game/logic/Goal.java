package com.pulso.game.logic;

import com.badlogic.gdx.math.MathUtils;

public class Goal {

    public float x, y;
    public float radius = 25f;

    public float displayAlpha = 0f;
    private float revealTimer = 0f;
    private static final float REVEAL_DURATION = 1.5f;

    public float pulseTimer = 0f;
    public float pulseScale = 1f;

    public boolean exploding = false;
    public float explosionRadius = 0f;
    public float explosionAlpha = 0f;

    public Goal(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public void reveal() {
        displayAlpha = 1f;
        revealTimer = REVEAL_DURATION;
    }

    public void update(float delta) {
        if (revealTimer > 0) {
            revealTimer -= delta;
            if (revealTimer <= 0) displayAlpha = 0;
            else if (revealTimer < 0.5f) displayAlpha = revealTimer / 0.5f;
        }

        pulseTimer += delta;
        pulseScale = 1.0f + 0.15f * MathUtils.sin(pulseTimer * 4f);

        if (exploding) {
            explosionRadius += delta * 600f;
            explosionAlpha -= delta * 1.5f;
            if (explosionAlpha <= 0) {
                explosionAlpha = 0;
                exploding = false;
            }
        }
    }

    public void triggerExplosion() {
        exploding = true;
        explosionRadius = radius;
        explosionAlpha = 1f;
    }

    public boolean checkCollision(Spark s) {
        float dx = x - s.x;
        float dy = y - s.y;
        return (dx*dx + dy*dy) < (radius + s.radius)*(radius + s.radius);
    }
}
