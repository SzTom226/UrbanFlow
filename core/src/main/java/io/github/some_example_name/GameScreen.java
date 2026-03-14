package io.github.some_example_name;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;

public class GameScreen extends ScreenAdapter {
    private final Main game;
    private Map map;

    public GameScreen(Main game) {
        this.game = game;
        this.map = new Map();
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // A térkép kirajzolása a Main-ből áthozott batch és shapeRenderer segítségével
        map.render(game.batch, game.shapeRenderer, 0, 0, delta);
    }

    @Override
    public void dispose() {
        map.dispose();
    }
}