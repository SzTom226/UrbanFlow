package io.github.some_example_name;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class Garage extends Tile{
    private Texture garage;

    public Garage(int x, int y, boolean editable) {
        super(x, y, editable);
        garage = new Texture("garage.png");
    }

    @Override
    public void render(SpriteBatch batch, int screenX, int screenY, int tileSize) {
        batch.draw(garage, screenX, screenY, tileSize, tileSize);
    }

    @Override
    public void dispose() {
        garage.dispose();
    }
}