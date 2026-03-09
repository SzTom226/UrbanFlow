package io.github.some_example_name;

import com.badlogic.gdx.graphics.Texture;

public class Water extends Tile {
    private Texture water;

    public Water(int x, int y, boolean editable) {
        super(x, y, editable);
        water = new Texture("water.png");
    }

    public void dispose() {
        water.dispose();
    }
}