package io.github.some_example_name;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

public class Game {
    private Map map;
    private Player player;
    private SpriteBatch batch;
    private ShapeRenderer shapeRenderer;

    public Game(SpriteBatch batch, ShapeRenderer shapeRenderer) {
        this.batch = batch;
        this.shapeRenderer = shapeRenderer;
        map = new Map();
        player = new Player(0, 0, "Player 1", this);
    }

    public void render() {
        // Render the map
        map.render(batch, shapeRenderer, 0, 0);
    }

    public void dispose() {
        map.dispose();
    }
}
