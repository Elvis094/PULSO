# Migration to libGDX Implementation Plan

This plan outlines the steps to migrate the "PULSO" game from a native Android `SurfaceView` implementation to the libGDX framework. This will improve rendering performance, ease cross-platform expansion, and allow for more complex game mechanics.

## User Review Required

> [!WARNING]
> This is a major architectural change. The project structure will shift from a single `app` module to a multi-module setup:
> - `core`: Contains all game logic and rendering using libGDX (platform-independent).
> - `android`: Contains Android-specific code and the `AndroidLauncher`.

- **Difficulty Increase**: Levels 2-4 will be redesigned with more obstacles, faster movement, or tighter passages.
- **Room Database**: libGDX core is platform-independent. To keep the Room database, it will remain in the `android` module or be interfaced through the `core` module using a listener/provider pattern.

## Proposed Changes

### Build Configuration

#### [build.gradle](file:///C:/Users/USER/Downloads/PULSO/build.gradle)
- Define libGDX versions and global dependencies.
- Configure `core` and `android` projects.

#### [settings.gradle](file:///C:/Users/USER/Downloads/PULSO/settings.gradle)
- Include `:core` and `:android` (renaming `app` to `android`).

---

### Core Module (`core`)
Create a new module for the game logic.

#### [NEW] [PulsoGame.java](file:///C:/Users/USER/Downloads/PULSO/core/src/main/java/com/pulso/game/PulsoGame.java)
- Main libGDX `Game` class to manage screens.

#### [NEW] [GameScreen.java](file:///C:/Users/USER/Downloads/PULSO/core/src/main/java/com/pulso/game/screens/GameScreen.java)
- Logic for rendering and updating the game state using `ShapeRenderer`.

#### [MIGRATED] [GameEngine.java](file:///C:/Users/USER/Downloads/PULSO/core/src/main/java/com/pulso/game/logic/GameEngine.java)
- Adapt logic to use libGDX math classes (`Vector2`, `Rectangle`).

#### [MIGRATED] [LevelBuilder.java](file:///C:/Users/USER/Downloads/PULSO/core/src/main/java/com/pulso/game/logic/LevelBuilder.java)
- Redesign levels 2-4 to be harder.

---

### Android Module (`android`)
Rename the existing `app` module to `android`.

#### [AndroidLauncher.java](file:///C:/Users/USER/Downloads/PULSO/android/src/main/java/com/pulso/game/AndroidLauncher.java)
- New entry point for libGDX on Android.

#### [GameActivity.java](file:///C:/Users/USER/Downloads/PULSO/android/src/main/java/com/pulso/game/activities/GameActivity.java)
- Update to launch the libGDX activity.

## Verification Plan

### Automated Tests
- Run `./gradlew test` (if unit tests are added).

### Manual Verification
- Deploy to Android device/emulator: `deploy(ANDROID_APP, PULSO.android.main, DEFAULT_ACTIVITY, RUN)`.
- Verify level 1 (Tutorial) remains playable.
- Verify levels 2-4 show increased difficulty.
- Verify score saving still works via Room.
