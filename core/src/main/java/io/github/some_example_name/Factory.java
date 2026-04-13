package io.github.some_example_name;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class Factory extends Tile {
    private Texture factory;

    public Factory(int x, int y, boolean editable, Direction dir, Texture factory) {
        super(x, y, editable, dir);
        this.factory = factory;
    }
    
    @Override
    public void render(SpriteBatch batch, int screenX, int screenY, int tileSize) {
        batch.draw(factory, screenX, screenY, tileSize, tileSize);
    }

    @Override
    public void dispose() {
        factory.dispose();
    }

    @Override
    public int getCost() {
        return 0;
    }

    
    @Override
    public String getTypeName() {
        return "Factory";
    }
}
