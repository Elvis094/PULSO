package com.pulso.game.game;

import android.graphics.RectF;
import java.util.List;

/**
 * La chispa de luz — el protagonista.
 * Movimiento tipo billar: se lanza y rebota contra las paredes.
 */
public class Spark {

    public float x, y;
    public float vx, vy;        // velocidad
    public float radius = 18f;  // radio de colisión

    private static final float FRICTION      = 0.992f;   // ralentización gradual
    private static final float MIN_SPEED     = 30f;
    private static final float MAX_SPEED     = 1800f;

    public boolean launched  = false;
    public boolean isDragging = false;

    // Punto de inicio del drag para el slingshot
    public float dragStartX, dragStartY;
    public float dragCurrentX, dragCurrentY;

    // Partículas de estela
    public static class TrailPoint {
        public float x, y, alpha;
        public TrailPoint(float x, float y) { this.x=x; this.y=y; this.alpha=1f; }
    }
    public java.util.LinkedList<TrailPoint> trail = new java.util.LinkedList<>();
    private static final int MAX_TRAIL = 20;

    public int bounceCount = 0;

    public Spark(float x, float y) {
        this.x = x;
        this.y = y;
    }

    /** Inicia el arrastre (slingshot) */
    public void startDrag(float fx, float fy) {
        if (launched) return;
        isDragging = true;
        dragStartX = fx;
        dragStartY = fy;
        dragCurrentX = fx;
        dragCurrentY = fy;
    }

    public void updateDrag(float fx, float fy) {
        dragCurrentX = fx;
        dragCurrentY = fy;
    }

    /** Lanza la chispa con el vector del slingshot */
    public void release() {
        if (!isDragging) return;
        isDragging = false;

        float dx = dragStartX - dragCurrentX;
        float dy = dragStartY - dragCurrentY;
        float initialSpeed = (float) Math.sqrt(dx*dx + dy*dy) * 4.5f;
        float speed = Math.min(initialSpeed, MAX_SPEED);

        if (speed < 60f) return; // tap muy corto, no lanzar

        float angle = (float) Math.atan2(dy, dx);
        vx = (float) Math.cos(angle) * speed;
        vy = (float) Math.sin(angle) * speed;
        launched = true;
    }

    /** Actualiza posición, aplica fricción, detecta colisiones */
    public void update(float delta, List<Wall> walls, float screenW, float screenH) {
        if (!launched) return;

        // Guarda trail
        trail.addFirst(new TrailPoint(x, y));
        if (trail.size() > MAX_TRAIL) trail.removeLast();
        for (TrailPoint tp : trail) tp.alpha -= 0.05f;

        x += vx * delta;
        y += vy * delta;

        float speed = (float) Math.sqrt(vx*vx + vy*vy);
        if (speed > MIN_SPEED) {
            vx *= FRICTION;
            vy *= FRICTION;
        } else {
            vx = 0; vy = 0;
            launched = false;
        }

        // Rebote en bordes de pantalla
        if (x - radius < 0) {
            x = radius;
            vx = Math.abs(vx);
            bounceCount++;
        }
        if (x + radius > screenW) {
            x = screenW - radius;
            vx = -Math.abs(vx);
            bounceCount++;
        }
        if (y - radius < 0) {
            y = radius;
            vy = Math.abs(vy);
            bounceCount++;
        }
        if (y + radius > screenH) {
            y = screenH - radius;
            vy = -Math.abs(vy);
            bounceCount++;
        }

        // Colisión con paredes
        for (Wall wall : walls) {
            if (wall.type == Wall.Type.DARK_MATTER) {
                // Materia oscura: colisión sin rebote (absorbe)
                if (collidesRect(wall.getRect())) {
                    handleWallCollision(wall, true);
                }
            } else {
                if (collidesRect(wall.getRect())) {
                    float restitution = (wall.type == Wall.Type.CRYSTAL) ? 1.0f : 0.85f;
                    handleWallCollision(wall, false);
                    vx *= restitution;
                    vy *= restitution;
                    wall.onImpact();
                }
            }
        }
    }

    private boolean collidesRect(RectF r) {
        float nearX = Math.max(r.left, Math.min(x, r.right));
        float nearY = Math.max(r.top,  Math.min(y, r.bottom));
        float dx = x - nearX;
        float dy = y - nearY;
        return dx*dx + dy*dy < radius * radius;
    }

    private void handleWallCollision(Wall wall, boolean absorb) {
        RectF r = wall.getRect();
        float nearX = Math.max(r.left, Math.min(x, r.right));
        float nearY = Math.max(r.top,  Math.min(y, r.bottom));
        float dx = x - nearX;
        float dy = y - nearY;

        float overlapX = (x < r.left || x > r.right) ? Math.abs(dx) - radius : Float.MAX_VALUE;
        float overlapY = (y < r.top  || y > r.bottom) ? Math.abs(dy) - radius : Float.MAX_VALUE;

        if (absorb) {
            // Materia oscura: frena
            vx *= 0.3f;
            vy *= 0.3f;
            return;
        }

        if (Math.abs(dx) <= Math.abs(dy) || overlapX < overlapY) {
            vx = -vx;
            x = (dx < 0) ? r.left - radius : r.right + radius;
        } else {
            vy = -vy;
            y = (dy < 0) ? r.top - radius : r.bottom + radius;
        }
        bounceCount++;
    }
}
