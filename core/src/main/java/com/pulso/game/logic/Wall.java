package com.pulso.game.logic;

import com.badlogic.gdx.math.Rectangle;

public class Wall {

    public enum Type {
        NORMAL,       // Pared normal
        CRYSTAL,      // Cristal - rebote 100%
        PENDULUM,     // Móvil - va y vuelve
        DARK_MATTER   // Bloquea el sonar (no se ilumina)
    }

    public float x, y, width, height;
    public Type type;

    // Para el efecto de revelado por sonar
    public float alpha = 0f;
    private static final float REVEAL_DURATION = 1.2f;
    private float revealTimer = 0f;

    // Para paredes tipo péndulo
    public float pendulumRange = 0f;
    public float pendulumSpeed = 0f;
    private float pendulumTime = 0f;
    private final float pendulumOriginX, pendulumOriginY;
    public boolean pendulumHorizontal = true;

    // Para impacto de chispa
    public float impactAlpha = 0f;
    private float impactTimer = 0f;

    public Wall(float x, float y, float width, float height, Type type) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.type = type;
        this.pendulumOriginX = x;
        this.pendulumOriginY = y;
    }

    public void setPendulum(float range, float speed, boolean horizontal) {
        this.pendulumRange = range;
        this.pendulumSpeed = speed;
        this.pendulumHorizontal = horizontal;
    }

    public void reveal() {
        if (type == Type.DARK_MATTER) return;
        alpha = 1f;
        revealTimer = REVEAL_DURATION;
    }

    public void onImpact() {
        impactAlpha = 1f;
        impactTimer = 0.4f;
    }

    public void update(float delta) {
        if (revealTimer > 0) {
            revealTimer -= delta;
            if (revealTimer <= 0) {
                revealTimer = 0;
                alpha = 0f;
            } else if (revealTimer < 0.4f) {
                alpha = revealTimer / 0.4f;
            }
        }

        if (impactTimer > 0) {
            impactTimer -= delta;
            impactAlpha = Math.max(0f, impactTimer / 0.4f);
        }

        if (type == Type.PENDULUM && pendulumRange > 0) {
            pendulumTime += delta * pendulumSpeed;
            float offset = (float) Math.sin(pendulumTime) * pendulumRange;
            if (pendulumHorizontal) {
                x = pendulumOriginX + offset;
            } else {
                y = pendulumOriginY + offset;
            }
        }
    }

    public Rectangle getRect() {
        return new Rectangle(x, y, width, height);
    }
}
