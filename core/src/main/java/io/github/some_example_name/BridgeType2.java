package io.github.some_example_name;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class BridgeType2 extends Bridge {
    private Texture bridge;

    public BridgeType2(int x, int y, boolean editable, boolean horizontal) {
        super(x, y, editable, horizontal);
        bridge = new Texture("bridge2.png");
    }

    @Override
    public void render(SpriteBatch batch, int screenX, int screenY, int tileSize) {
        batch.draw(bridge, screenX, screenY, tileSize, tileSize);
    }

    @Override
    public void dispose() {
        bridge.dispose();
    }
}