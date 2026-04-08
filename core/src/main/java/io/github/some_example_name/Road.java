package io.github.some_example_name;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class Road extends RoadType {
    private Texture road;
    private final int cost = 250;

    public Road(int x, int y, boolean editable, Direction dir) {
        super(x, y, editable, dir);
        road = new Texture("road.png");
    }

    @Override
    public void render(SpriteBatch batch, int screenX, int screenY, int tileSize) {
        float rotation = direction.toRotation();
        batch.draw(road, screenX, screenY, tileSize / 2f, tileSize / 2f, tileSize, tileSize, 1, 1, rotation, 0, 0, road.getWidth(), road.getHeight(), false, false);
    }

    @Override
    public void dispose() {
        road.dispose();
    }

    @Override
    public int getCost() {
        return this.cost;
    }

    @Override
    public String getTypeName() {
        return "Road";
    }
}