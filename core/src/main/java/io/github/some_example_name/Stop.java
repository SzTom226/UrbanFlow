package io.github.some_example_name;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class Stop extends Tile{
    private Texture stop;
    private final int cost = 700;

    public Stop(int x, int y, boolean editable, Direction dir) {
        super(x, y, editable, dir);
        stop = new Texture("stop.png");
    }

    @Override
    public void render(SpriteBatch batch, int screenX, int screenY, int tileSize) {
        float rotation = direction.toRotation();
        batch.draw(stop, screenX, screenY, tileSize / 2f, tileSize / 2f,
            tileSize, tileSize, 1, 1, rotation, 0, 0,
            stop.getWidth(), stop.getHeight(), false, false);
    }

    @Override
    public void dispose() {
        stop.dispose();
    }

    @Override
    public int getCost() {
        return this.cost;
    }

    @Override
    public String getTypeName() {
        return "Stop";
    }
}