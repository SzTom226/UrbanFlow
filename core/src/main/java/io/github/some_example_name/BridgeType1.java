package io.github.some_example_name;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class BridgeType1 extends Bridge {
    private Texture bridge;

    public BridgeType1(int x, int y, boolean editable, boolean horizontal) {
        super(x, y, editable, horizontal);
        bridge = new Texture("bridge1.png");
    }

    @Override
    public void render(SpriteBatch batch, int screenX, int screenY, int tileSize) {
        float rotation = horizontal ? 0 : 90;
        batch.draw(bridge, screenX, screenY, tileSize / 2f, tileSize / 2f, tileSize, tileSize, 1, 1, rotation, 0, 0, bridge.getWidth(), bridge.getHeight(), false, false);
    }

    @Override
    public void dispose() {
        bridge.dispose();
    }
}