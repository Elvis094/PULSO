package com.pulso.game.game;

import android.graphics.RectF;

/**
 * Representa una pared o obstáculo en el nivel.
 * Puede ser estática, móvil (péndulo), cristal (100% rebote) o materia oscura (bloquea sonar).
 */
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
    public float alpha = 0f;                // 0 = invisible, 1 = visible
    private static final float REVEAL_DURATION = 1.2f; // segundos visible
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

    /** Configura esta pared como péndulo */
    public void setPendulum(float range, float speed, boolean horizontal) {
        this.pendulumRange = range;
        this.pendulumSpeed = speed;
        this.pendulumHorizontal = horizontal;
    }

    /** Revela la pared (llamado cuando el sonar la toca) */
    public void reveal() {
        if (type == Type.DARK_MATTER) return; // La materia oscura nunca se revela
        alpha = 1f;
        revealTimer = REVEAL_DURATION;
    }

    /** Destella al recibir impacto de la chispa */
    public void onImpact() {
        impactAlpha = 1f;
        impactTimer = 0.4f;
    }

    /** Actualiza el estado de la pared (fade, movimiento) */
    public void update(float delta) {
        // Fade del sonar
        if (revealTimer > 0) {
            revealTimer -= delta;
            if (revealTimer <= 0) {
                revealTimer = 0;
                alpha = 0f;
            } else if (revealTimer < 0.4f) {
                alpha = revealTimer / 0.4f;
            }
        }

        // Fade del impacto
        if (impactTimer > 0) {
            impactTimer -= delta;
            impactAlpha = Math.max(0f, impactTimer / 0.4f);
        }

        // Movimiento de péndulo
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

    /** Rectángulo actual de colisión */
    public RectF getRect() {
        return new RectF(x, y, x + width, y + height);
    }

    public float getAlpha()       { return alpha; }
    public float getImpactAlpha() { return impactAlpha; }
}
