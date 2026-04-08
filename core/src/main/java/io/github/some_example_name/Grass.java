package io.github.some_example_name;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class Grass extends Tile {
    private Texture grass;

    public Grass(int x, int y, boolean editable, Direction dir, Texture grass) {
        super(x, y, editable, dir);
        this.grass = grass;
    }

    @Override
    public void render(SpriteBatch batch, int screenX, int screenY, int tileSize) {
        batch.draw(grass, screenX, screenY, tileSize, tileSize);
    }

    @Override
    public void dispose() {
        grass.dispose();
    }

    @Override
    public int getCost() {
        return 0;
    }

    
    @Override
    public String getTypeName() {
        return "Grass";
    }
}