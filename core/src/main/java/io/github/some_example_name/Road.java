package io.github.some_example_name;

import com.badlogic.gdx.graphics.Texture;

public class Road extends RoadType {
    private Texture road;

    public Road(int x, int y, boolean editable) {
        super(x, y, editable);
        road = new Texture("road.png");
    }

    public void dispose() {
        road.dispose();
    }
}