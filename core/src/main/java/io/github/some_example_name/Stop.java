package io.github.some_example_name;

import com.badlogic.gdx.graphics.Texture;

public class Stop extends Tile{
    private Texture stop;

    public Stop(int x, int y, boolean editable) {
        super(x, y, editable);
        stop = new Texture("stop.png");
    }

    public void dispose() {
        stop.dispose();
    }
}