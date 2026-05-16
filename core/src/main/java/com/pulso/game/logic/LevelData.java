package com.pulso.game.logic;

import java.util.List;

public class LevelData {
    public float spawnX, spawnY;
    public float goalX, goalY;
    public List<Wall> walls;
    public int number;
    public String name;

    public LevelData(float sx, float sy, float gx, float gy, List<Wall> walls, int num, String name) {
        this.spawnX = sx;
        this.spawnY = sy;
        this.goalX  = gx;
        this.goalY  = gy;
        this.walls  = walls;
        this.number = num;
        this.name   = name;
    }
}
