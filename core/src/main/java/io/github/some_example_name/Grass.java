package io.github.some_example_name;

import com.badlogic.gdx.graphics.Texture;

public class Grass extends Tile {
    private Texture grass;

    public Grass(int x, int y, boolean editable) {
        super(x, y, editable);
        grass = new Texture("grass.png");
    }

    public void dispose() {
        grass.dispose();
    }
}