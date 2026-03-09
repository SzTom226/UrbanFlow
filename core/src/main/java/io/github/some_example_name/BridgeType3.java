package io.github.some_example_name;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class BridgeType3 extends Bridge {
    private Texture bridge;

    public BridgeType3(int x, int y, boolean editable) {
        super(x, y, editable);
        bridge = new Texture("bridge3.png");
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