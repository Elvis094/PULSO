package com.pulso.game.game;

import java.util.List;

/**
 * Contiene todos los datos de un nivel: spawn, meta, paredes.
 */
public class LevelData {

    public final float spawnX, spawnY;
    public final float goalX,  goalY;
    public final List<Wall> walls;
    public final int levelNumber;
    public final String name;

    public LevelData(float spawnX, float spawnY,
                     float goalX, float goalY,
                     List<Wall> walls,
                     int levelNumber, String name) {
        this.spawnX = spawnX;
        this.spawnY = spawnY;
        this.goalX  = goalX;
        this.goalY  = goalY;
        this.walls  = walls;
        this.levelNumber = levelNumber;
        this.name   = name;
    }
}
