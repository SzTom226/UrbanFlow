package io.github.some_example_name;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class Garage extends Tile{
    private Texture garage;
    private final int cost = 1500;

    public Garage(int x, int y, boolean editable, Direction dir) {
        super(x, y, editable, dir);
        garage = new Texture("garage.png");
    }

    @Override
    public void render(SpriteBatch batch, int screenX, int screenY, int tileSize) {
        float rotation = direction.toRotation();
        batch.draw(garage, screenX, screenY, tileSize / 2f, tileSize / 2f,
            tileSize, tileSize, 1, 1, rotation, 0, 0,
            garage.getWidth(), garage.getHeight(), false, false);
    }

    @Override
    public void dispose() {
        garage.dispose();
    }

    @Override
    public int getCost() {
        return this.cost;
    }

    
    @Override
    public String getTypeName() {
        return "Garage";
    }
}