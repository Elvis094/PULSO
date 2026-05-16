package com.pulso.game.logic;

import java.util.ArrayList;
import java.util.List;

public class LevelBuilder {

    public static LevelData buildLevel(int level, float screenW, float screenH) {
        switch (level) {
            case 2: return buildLevel2(screenW, screenH);
            case 3: return buildLevel3(screenW, screenH);
            case 4: return buildLevel4(screenW, screenH);
            default: return buildLevel1(screenW, screenH);
        }
    }

    private static LevelData buildLevel1(float W, float H) {
        List<Wall> walls = new ArrayList<>();
        float thick = W * 0.05f;
        walls.add(new Wall(W*0.1f, H*0.15f, W*0.5f, thick, Wall.Type.NORMAL));
        walls.add(new Wall(W*0.1f, H*0.15f, thick, H*0.4f, Wall.Type.NORMAL));
        walls.add(new Wall(W*0.1f, H*0.55f, W*0.6f, thick, Wall.Type.NORMAL));
        walls.add(new Wall(W*0.55f, H*0.3f, thick, H*0.25f, Wall.Type.NORMAL));
        walls.add(new Wall(W*0.7f, H*0.3f, thick, H*0.45f, Wall.Type.NORMAL));
        walls.add(new Wall(W*0.55f, H*0.3f, W*0.2f, thick, Wall.Type.NORMAL));
        return new LevelData(W * 0.2f, H * 0.85f, W * 0.75f, H * 0.2f, walls, 1, "El Vacío");
    }

    private static LevelData buildLevel2(float W, float H) {
        List<Wall> walls = new ArrayList<>();
        float thick = W * 0.04f;
        // Marcos más cerrados
        walls.add(new Wall(W*0.05f, H*0.05f, W*0.9f, thick, Wall.Type.NORMAL));
        walls.add(new Wall(W*0.05f, H*0.95f, W*0.9f, thick, Wall.Type.NORMAL));
        // Más cristales y más pequeños (difícil de predecir)
        walls.add(new Wall(W*0.2f,  H*0.2f, thick*0.5f, H*0.3f, Wall.Type.CRYSTAL));
        walls.add(new Wall(W*0.4f,  H*0.5f, thick*0.5f, H*0.3f, Wall.Type.CRYSTAL));
        walls.add(new Wall(W*0.6f,  H*0.2f, thick*0.5f, H*0.3f, Wall.Type.CRYSTAL));
        walls.add(new Wall(W*0.8f,  H*0.5f, thick*0.5f, H*0.3f, Wall.Type.CRYSTAL));
        // Bloque central
        walls.add(new Wall(W*0.45f, H*0.45f, W*0.1f, W*0.1f, Wall.Type.NORMAL));
        return new LevelData(W * 0.1f, H * 0.1f, W * 0.9f, H * 0.9f, walls, 2, "Espejos Rotos");
    }

    private static LevelData buildLevel3(float W, float H) {
        List<Wall> walls = new ArrayList<>();
        float thick = W * 0.05f;
        // Péndulos más rápidos y en rutas críticas
        Wall p1 = new Wall(W*0.2f, H*0.5f, W*0.2f, thick, Wall.Type.PENDULUM);
        p1.setPendulum(W*0.3f, 3.0f, true);
        walls.add(p1);
        Wall p2 = new Wall(W*0.6f, H*0.3f, thick, H*0.4f, Wall.Type.PENDULUM);
        p2.setPendulum(H*0.2f, 4.0f, false);
        walls.add(p2);
        // Paredes que obligan a pasar por los péndulos
        walls.add(new Wall(0, H*0.4f, W*0.2f, thick, Wall.Type.NORMAL));
        walls.add(new Wall(W*0.8f, H*0.6f, W*0.2f, thick, Wall.Type.NORMAL));
        return new LevelData(W * 0.5f, H * 0.9f, W * 0.5f, H * 0.1f, walls, 3, "El Péndulo");
    }

    private static LevelData buildLevel4(float W, float H) {
        List<Wall> walls = new ArrayList<>();
        float thick = W * 0.05f;
        // Laberinto de materia oscura
        walls.add(new Wall(W*0.2f, H*0.2f, W*0.6f, H*0.6f, Wall.Type.DARK_MATTER));
        // Solo entradas estrechas con cristales
        walls.add(new Wall(W*0.15f, H*0.45f, W*0.1f, thick, Wall.Type.CRYSTAL));
        walls.add(new Wall(W*0.75f, H*0.45f, W*0.1f, thick, Wall.Type.CRYSTAL));
        // Paredes externas
        walls.add(new Wall(W*0.05f, H*0.05f, W*0.9f, thick, Wall.Type.NORMAL));
        walls.add(new Wall(W*0.05f, H*0.95f, W*0.9f, thick, Wall.Type.NORMAL));
        return new LevelData(W * 0.1f, H * 0.5f, W * 0.9f, H * 0.5f, walls, 4, "Materia Oscura");
    }
}
