package io.github.some_example_name;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class Road extends RoadType {
    private Texture road;

    public Road(int x, int y, boolean editable) {
        super(x, y, editable);
        road = new Texture("road.png");
    }

    @Override
    public void render(SpriteBatch batch, int screenX, int screenY, int tileSize) {
        batch.draw(road, screenX, screenY, tileSize, tileSize);
    }

    @Override
    public void dispose() {
        road.dispose();
    }
}