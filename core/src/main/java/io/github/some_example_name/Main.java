package io.github.some_example_name;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class Main extends ApplicationAdapter {
    SpriteBatch batch;
    Map map;

    @Override
    public void create() {
        batch = new SpriteBatch();
        map = new Map();
    }

    @Override
    public void render() {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        batch.begin();
        // Példa: kirajzoljuk a mapot koordinátára (0,0)
        map.render(batch, 0, 0);
        batch.end();
    }

    @Override
    public void dispose() {
        batch.dispose();
        map.dispose();
    }
}