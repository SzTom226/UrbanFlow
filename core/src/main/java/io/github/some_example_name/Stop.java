package io.github.some_example_name;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class Stop extends Tile{
    private Texture stop;

    public Stop(int x, int y, boolean editable) {
        super(x, y, editable);
        stop = new Texture("stop.png");
    }

    @Override
    public void render(SpriteBatch batch, int screenX, int screenY, int tileSize) {
        batch.draw(stop, screenX, screenY, tileSize, tileSize);
    }

    @Override
    public void dispose() {
        stop.dispose();
    }
}