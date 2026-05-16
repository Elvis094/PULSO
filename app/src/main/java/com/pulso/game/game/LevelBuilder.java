package com.pulso.game.game;

import java.util.ArrayList;
import java.util.List;

/**
 * Construye los 4 niveles del juego.
 * Coordenadas en proporción a la pantalla (normalizadas 0..1),
 * se escalan al tamaño real en LevelData.
 */
public class LevelBuilder {

    public static LevelData buildLevel(int level, float screenW, float screenH) {
        switch (level) {
            case 2: return buildLevel2(screenW, screenH);
            case 3: return buildLevel3(screenW, screenH);
            case 4: return buildLevel4(screenW, screenH);
            default: return buildLevel1(screenW, screenH);
        }
    }

    // ----------------------------------------------------------------
    // NIVEL 1 — El Vacío: pasillo en L con paredes estáticas
    // ----------------------------------------------------------------
    private static LevelData buildLevel1(float W, float H) {
        List<Wall> walls = new ArrayList<>();
        float thick = W * 0.05f;

        // Pasillo horizontal superior
        walls.add(new Wall(W*0.1f, H*0.15f, W*0.5f, thick, Wall.Type.NORMAL));
        // Pared vertical izquierda
        walls.add(new Wall(W*0.1f, H*0.15f, thick, H*0.4f, Wall.Type.NORMAL));
        // Pasillo medio
        walls.add(new Wall(W*0.1f, H*0.55f, W*0.6f, thick, Wall.Type.NORMAL));
        // Pared bloque
        walls.add(new Wall(W*0.55f, H*0.3f, thick, H*0.25f, Wall.Type.NORMAL));
        // Pared derecha
        walls.add(new Wall(W*0.7f, H*0.3f, thick, H*0.45f, Wall.Type.NORMAL));
        walls.add(new Wall(W*0.55f, H*0.3f, W*0.2f, thick, Wall.Type.NORMAL));

        return new LevelData(
                W * 0.2f, H * 0.85f,   // spawn
                W * 0.75f, H * 0.2f,   // meta
                walls,
                1,
                "El Vacío"
        );
    }

    // ----------------------------------------------------------------
    // NIVEL 2 — Espejos Rotos: cristal con rebote 100%
    // ----------------------------------------------------------------
    private static LevelData buildLevel2(float W, float H) {
        List<Wall> walls = new ArrayList<>();
        float thick = W * 0.04f;

        // Paredes normales (marco)
        walls.add(new Wall(W*0.05f, H*0.1f,  W*0.9f, thick, Wall.Type.NORMAL));
        walls.add(new Wall(W*0.05f, H*0.9f,  W*0.9f, thick, Wall.Type.NORMAL));

        // Cristales diagonales simulados como rectángulos delgados
        walls.add(new Wall(W*0.2f,  H*0.25f, thick*0.6f, H*0.25f, Wall.Type.CRYSTAL));
        walls.add(new Wall(W*0.45f, H*0.4f,  thick*0.6f, H*0.25f, Wall.Type.CRYSTAL));
        walls.add(new Wall(W*0.65f, H*0.2f,  thick*0.6f, H*0.3f,  Wall.Type.CRYSTAL));
        walls.add(new Wall(W*0.3f,  H*0.6f,  W*0.2f,    thick*0.6f, Wall.Type.CRYSTAL));
        walls.add(new Wall(W*0.6f,  H*0.55f, W*0.15f,   thick*0.6f, Wall.Type.CRYSTAL));

        // Bloques normales para guiar
        walls.add(new Wall(W*0.7f, H*0.65f, W*0.15f, thick, Wall.Type.NORMAL));
        walls.add(new Wall(W*0.1f, H*0.45f, W*0.1f,  thick, Wall.Type.NORMAL));

        return new LevelData(
                W * 0.15f, H * 0.8f,
                W * 0.8f,  H * 0.15f,
                walls,
                2,
                "Espejos Rotos"
        );
    }

    // ----------------------------------------------------------------
    // NIVEL 3 — El Péndulo: obstáculos que se mueven
    // ----------------------------------------------------------------
    private static LevelData buildLevel3(float W, float H) {
        List<Wall> walls = new ArrayList<>();
        float thick = W * 0.05f;

        // Paredes estáticas
        walls.add(new Wall(W*0.05f, H*0.2f, W*0.3f, thick, Wall.Type.NORMAL));
        walls.add(new Wall(W*0.65f, H*0.2f, W*0.3f, thick, Wall.Type.NORMAL));
        walls.add(new Wall(W*0.35f, H*0.7f, W*0.3f, thick, Wall.Type.NORMAL));

        // Péndulos horizontales
        Wall p1 = new Wall(W*0.3f, H*0.38f, W*0.15f, thick, Wall.Type.PENDULUM);
        p1.setPendulum(W*0.2f, 1.2f, true);
        walls.add(p1);

        Wall p2 = new Wall(W*0.5f, H*0.55f, W*0.12f, thick, Wall.Type.PENDULUM);
        p2.setPendulum(W*0.18f, 1.8f, true);
        walls.add(p2);

        // Péndulo vertical
        Wall p3 = new Wall(W*0.2f, H*0.45f, thick, H*0.12f, Wall.Type.PENDULUM);
        p3.setPendulum(H*0.1f, 1.5f, false);
        walls.add(p3);

        Wall p4 = new Wall(W*0.7f, H*0.4f, thick, H*0.1f, Wall.Type.PENDULUM);
        p4.setPendulum(H*0.12f, 2.0f, false);
        walls.add(p4);

        return new LevelData(
                W * 0.15f, H * 0.88f,
                W * 0.82f, H * 0.12f,
                walls,
                3,
                "El Péndulo"
        );
    }

    // ----------------------------------------------------------------
    // NIVEL 4 — Materia Oscura: zonas que bloquean el sonar
    // ----------------------------------------------------------------
    private static LevelData buildLevel4(float W, float H) {
        List<Wall> walls = new ArrayList<>();
        float thick = W * 0.05f;

        // Paredes normales
        walls.add(new Wall(W*0.1f,  H*0.15f, W*0.8f, thick, Wall.Type.NORMAL));
        walls.add(new Wall(W*0.1f,  H*0.85f, W*0.8f, thick, Wall.Type.NORMAL));
        walls.add(new Wall(W*0.1f,  H*0.15f, thick,  H*0.7f, Wall.Type.NORMAL));
        walls.add(new Wall(W*0.9f,  H*0.15f, thick,  H*0.7f, Wall.Type.NORMAL));

        // Materia oscura (invisible al sonar)
        walls.add(new Wall(W*0.25f, H*0.3f,  W*0.2f, H*0.2f, Wall.Type.DARK_MATTER));
        walls.add(new Wall(W*0.55f, H*0.5f,  W*0.2f, H*0.2f, Wall.Type.DARK_MATTER));
        walls.add(new Wall(W*0.35f, H*0.65f, W*0.15f, H*0.1f, Wall.Type.DARK_MATTER));

        // Cristales mixtos
        walls.add(new Wall(W*0.5f,  H*0.25f, thick*0.6f, H*0.15f, Wall.Type.CRYSTAL));
        walls.add(new Wall(W*0.7f,  H*0.35f, thick*0.6f, H*0.2f,  Wall.Type.CRYSTAL));

        return new LevelData(
                W * 0.18f, H * 0.78f,
                W * 0.78f, H * 0.22f,
                walls,
                4,
                "Materia Oscura"
        );
    }
}
