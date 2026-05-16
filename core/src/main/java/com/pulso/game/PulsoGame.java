package com.pulso.game;

import com.badlogic.gdx.Game;
import com.pulso.game.screens.GameScreen;

public class PulsoGame extends Game {

    public interface ExternalInterface {
        void onLevelComplete(int level, int score, int pulsos, int rebotes);
        void onExit();
    }

    private final ExternalInterface externalInterface;
    private final int startLevel;

    public PulsoGame(ExternalInterface externalInterface, int startLevel) {
        this.externalInterface = externalInterface;
        this.startLevel = startLevel;
    }

    @Override
    public void create() {
        setScreen(new GameScreen(this, startLevel));
    }

    public ExternalInterface getExternalInterface() {
        return externalInterface;
    }
}
