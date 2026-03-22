package io.github.some_example_name;


import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;

public class GameScreen extends ScreenAdapter {
    private final Main game;
    private Game2 game2;

    public GameScreen(Main game, Game2 game2) {
        this.game = game;
        this.game2 = game2;
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // Update
        game2.act(delta);

        // Ha a HUD kért visszalépést, lezárjuk az aktuális játékállapotot és a főmenüre váltunk.
        if (game2.consumeMainMenuRequest()) {
            game2.dispose();
            game.setScreen(new MainMenuScreen(game));
            return;
        }
        
        // A térkép kirajzolása a Main-ből áthozott batch és shapeRenderer segítségével
        game2.render();
    }

    @Override
    public void dispose() {
        if (game2 != null) {
            game2.dispose();
            game2 = null;
        }
    }
}