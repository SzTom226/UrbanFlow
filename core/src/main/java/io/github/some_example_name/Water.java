package io.github.some_example_name;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class Water extends Tile {
    private Texture water;

    public Water(int x, int y, boolean editable, Direction dir) {
        super(x, y, editable, dir);
        water = new Texture("water.png");
    }

    @Override
    public void render(SpriteBatch batch, int screenX, int screenY, int tileSize) {
        batch.draw(water, screenX, screenY, tileSize, tileSize);
    }

    @Override
    public void dispose() {
        water.dispose();
    }

    @Override
    public int getCost() {
        return 0;
    }

        @Override
    public String getTypeName() {
        return "Water";
    }
}