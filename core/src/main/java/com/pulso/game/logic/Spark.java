package com.pulso.game.logic;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import java.util.LinkedList;
import java.util.List;

public class Spark {

    public float x, y;
    public Vector2 velocity = new Vector2();
    public float radius = 18f;

    private static final float FRICTION      = 0.992f;
    private static final float MIN_SPEED     = 30f;
    private static final float MAX_SPEED     = 1800f;

    public boolean launched  = false;
    public boolean isDragging = false;

    public Vector2 dragStart = new Vector2();
    public Vector2 dragCurrent = new Vector2();

    public static class TrailPoint {
        public float x, y, alpha;
        public TrailPoint(float x, float y) { this.x=x; this.y=y; this.alpha=1f; }
    }
    public LinkedList<TrailPoint> trail = new LinkedList<>();
    private static final int MAX_TRAIL = 20;

    public int bounceCount = 0;

    public Spark(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public void startDrag(float fx, float fy) {
        if (launched) return;
        isDragging = true;
        dragStart.set(fx, fy);
        dragCurrent.set(fx, fy);
    }

    public void updateDrag(float fx, float fy) {
        dragCurrent.set(fx, fy);
    }

    public void release() {
        if (!isDragging) return;
        isDragging = false;

        float dx = dragStart.x - dragCurrent.x;
        float dy = dragStart.y - dragCurrent.y;
        float speed = (float) Math.sqrt(dx*dx + dy*dy) * 4.5f;
        speed = Math.min(speed, MAX_SPEED);

        if (speed < 60f) return;

        float angle = MathUtils.atan2(dy, dx);
        velocity.set(MathUtils.cos(angle) * speed, MathUtils.sin(angle) * speed);
        launched = true;
    }

    public void update(float delta, List<Wall> walls, float screenW, float screenH) {
        if (!launched) return;

        trail.addFirst(new TrailPoint(x, y));
        if (trail.size() > MAX_TRAIL) trail.removeLast();
        for (TrailPoint tp : trail) tp.alpha -= 0.05f;

        x += velocity.x * delta;
        y += velocity.y * delta;

        if (velocity.len() > MIN_SPEED) {
            velocity.scl(FRICTION);
        } else {
            velocity.setZero();
            launched = false;
        }

        if (x - radius < 0) {
            x = radius;
            velocity.x = Math.abs(velocity.x);
            bounceCount++;
        }
        if (x + radius > screenW) {
            x = screenW - radius;
            velocity.x = -Math.abs(velocity.x);
            bounceCount++;
        }
        if (y - radius < 0) {
            y = radius;
            velocity.y = Math.abs(velocity.y);
            bounceCount++;
        }
        if (y + radius > screenH) {
            y = screenH - radius;
            velocity.y = -Math.abs(velocity.y);
            bounceCount++;
        }

        for (Wall wall : walls) {
            Rectangle r = wall.getRect();
            if (collidesRect(r)) {
                if (wall.type == Wall.Type.DARK_MATTER) {
                    velocity.scl(0.3f);
                } else {
                    float restitution = (wall.type == Wall.Type.CRYSTAL) ? 1.0f : 0.85f;
                    handleWallCollision(r);
                    velocity.scl(restitution);
                    wall.onImpact();
                }
            }
        }
    }

    private boolean collidesRect(Rectangle r) {
        float nearX = MathUtils.clamp(x, r.x, r.x + r.width);
        float nearY = MathUtils.clamp(y, r.y, r.y + r.height);
        float dx = x - nearX;
        float dy = y - nearY;
        return dx*dx + dy*dy < radius * radius;
    }

    private void handleWallCollision(Rectangle r) {
        float nearX = MathUtils.clamp(x, r.x, r.x + r.width);
        float nearY = MathUtils.clamp(y, r.y, r.y + r.height);
        float dx = x - nearX;
        float dy = y - nearY;

        if (Math.abs(dx) <= Math.abs(dy)) {
            velocity.y = -velocity.y;
            y = (dy < 0) ? r.y - radius : r.y + r.height + radius;
        } else {
            velocity.x = -velocity.x;
            x = (dx < 0) ? r.x - radius : r.x + r.width + radius;
        }
        bounceCount++;
    }
}
