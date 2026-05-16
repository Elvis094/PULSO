package com.pulso.game.game;

/**
 * La meta — el núcleo brillante que palpita en la oscuridad.
 */
public class Goal {

    public float x, y;
    public float radius = 28f;
    private float pulseTime = 0f;
    public float pulseScale = 1f;

    // Revelado por sonar
    public float alpha = 0.25f;  // Siempre un poco visible (palpita suavemente)
    private float sonarAlpha = 0f;
    private float sonarTimer = 0f;

    // Explosión al completar nivel
    public boolean exploding = false;
    private float explosionTimer = 0f;
    public float explosionRadius = 0f;
    public float explosionAlpha = 1f;

    public Goal(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public void update(float delta) {
        pulseTime += delta * 2.5f;
        pulseScale = 1f + 0.2f * (float) Math.sin(pulseTime);

        // Fade del sonar
        if (sonarTimer > 0) {
            sonarTimer -= delta;
            sonarAlpha = Math.max(0.25f, sonarTimer / 1.5f);
        }

        // Explosión
        if (exploding) {
            explosionTimer += delta;
            explosionRadius = explosionTimer * 800f;
            explosionAlpha = 1f - explosionTimer * 1.5f;
            if (explosionAlpha <= 0) {
                exploding = false;
                explosionAlpha = 0f;
            }
        }
    }

    public void reveal() {
        sonarAlpha = 1f;
        sonarTimer = 1.5f;
    }

    public void triggerExplosion() {
        exploding = true;
        explosionTimer = 0f;
        explosionRadius = 0f;
    }

    /** ¿La chispa llegó a la meta? */
    public boolean checkCollision(Spark spark) {
        float dx = spark.x - x;
        float dy = spark.y - y;
        float dist = (float) Math.sqrt(dx*dx + dy*dy);
        return dist < radius + spark.radius;
    }

    public float getDisplayAlpha() {
        return Math.max(alpha, sonarAlpha);
    }
}
