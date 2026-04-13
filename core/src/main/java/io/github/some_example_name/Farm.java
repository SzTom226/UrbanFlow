package io.github.some_example_name;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class Farm extends Tile{
    private Texture farm;

    public Farm(int x, int y, boolean editable, Direction dir, Texture farm) {
        super(x, y, editable, dir);
        this.farm = farm;
    }
    
    @Override
    public void render(SpriteBatch batch, int screenX, int screenY, int tileSize) {
        batch.draw(farm, screenX, screenY, tileSize, tileSize);
    }

    @Override
    public void dispose() {
        farm.dispose();
    }

    @Override
    public int getCost() {
        return 0;
    }

    
    @Override
    public String getTypeName() {
        return "Farm";
    }
}
