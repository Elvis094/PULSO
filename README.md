# PULSO — Juego de Ecolocalización
## Requisitos
- Android Studio Hedgehog (2023.1.1) o superior
- JDK 17
- SDK mínimo: Android 7.0 (API 24)
- SDK objetivo: Android 14 (API 34)

## Cómo abrir en Android Studio

1. Descomprime el ZIP del proyecto
2. Abre Android Studio → **File → Open**
3. Selecciona la carpeta raíz `PULSO/`
4. Espera a que Gradle sincronice (primera vez descarga dependencias ~30s)
5. Conecta un dispositivo Android o abre un emulador
6. Presiona **▶ Run 'app'**

## Estructura del proyecto

```
PULSO/
├── app/src/main/
│   ├── java/com/pulso/game/
│   │   ├── activities/
│   │   │   ├── SplashActivity.java      ← Pantalla de inicio
│   │   │   ├── MenuActivity.java        ← Selección de nivel
│   │   │   ├── GameActivity.java        ← Contenedor del juego
│   │   │   └── ScoreActivity.java       ← Tabla de scores
│   │   ├── database/
│   │   │   ├── ScoreEntity.java         ← Entidad Room
│   │   │   ├── ScoreDao.java            ← Queries SQL
│   │   │   ├── PulsoDatabase.java       ← Singleton Room
│   │   │   └── ScoreRepository.java     ← Acceso async a DB
│   │   └── game/
│   │       ├── GameView.java            ← SurfaceView + render
│   │       ├── GameEngine.java          ← Lógica principal
│   │       ├── Spark.java               ← La chispa (jugador)
│   │       ├── Wall.java                ← Paredes y obstáculos
│   │       ├── Goal.java                ← La meta pulsante
│   │       ├── PulseWave.java           ← Onda de sonar
│   │       ├── LevelBuilder.java        ← Constructor de niveles
│   │       └── LevelData.java           ← Datos de un nivel
│   └── res/
│       ├── layout/                      ← XMLs de pantallas
│       ├── drawable/                    ← Botón outline
│       └── values/themes.xml            ← Tema oscuro
```

## Mecánicas por nivel

| Nivel | Nombre | Mecánica especial |
|-------|--------|-------------------|
| 1 | El Vacío | Tutorial — paredes estáticas |
| 2 | Espejos Rotos | Cristal = rebote 100% (CYAN) |
| 3 | El Péndulo | Obstáculos móviles (NARANJA) |
| 4 | Materia Oscura | Zonas que bloquean el sonar (ROJO tenue) |

## Controles

- **Toca la pantalla** → emite pulso de sonar (revela paredes 1 segundo)
- **Toca tu chispa + arrastra** → apunta el lanzamiento (slingshot)
- **Suelta** → la chispa sale disparada y rebota

## Base de datos (Room)

- Tabla `scores`: id, level, score, pulsos, rebotes, timestamp, fecha
- Score = 10000 − (pulsos × 150) − (tiempo × 20) + (rebotes × 5)
- Top 20 scores globales en pantalla de scores

## Dependencias

```gradle
implementation 'androidx.appcompat:appcompat:1.6.1'
implementation 'androidx.room:room-runtime:2.6.1'
annotationProcessor 'androidx.room:room-compiler:2.6.1'
```
Sin LibGDX — usa Canvas puro de Android para máxima compatibilidad.
