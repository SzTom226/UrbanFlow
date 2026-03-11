package io.github.some_example_name;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class Road extends RoadType {
    private Texture road;

    public Road(int x, int y, boolean editable, boolean horizontal) {
        super(x, y, editable, horizontal);
        road = new Texture("road.png");
    }

    @Override
    public void render(SpriteBatch batch, int screenX, int screenY, int tileSize) {
        float rotation = horizontal ? 0 : 90;
        batch.draw(road, screenX, screenY, tileSize / 2f, tileSize / 2f, tileSize, tileSize, 1, 1, rotation, 0, 0, road.getWidth(), road.getHeight(), false, false);
    }

    @Override
    public void dispose() {
        road.dispose();
    }
}