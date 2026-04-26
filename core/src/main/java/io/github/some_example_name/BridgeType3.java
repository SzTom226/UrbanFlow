package io.github.some_example_name;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class BridgeType3 extends Bridge {
    private final int cost = 3500;
    private final int maxDistance = 15;
    private final int speedLimit = 90;

    private Texture bridge;

    public BridgeType3(int x, int y, boolean editable, Direction dir) {
        super(x, y, editable, dir);
        bridge = new Texture("bridge3-placeholder.png");
    }

    @Override
    public void render(SpriteBatch batch, int screenX, int screenY, int tileSize) {
        float rotation = direction.toRotation();
        batch.draw(bridge, screenX, screenY, tileSize / 2f, tileSize / 2f, tileSize, tileSize, 1, 1, rotation, 0, 0, bridge.getWidth(), bridge.getHeight(), false, false);
    }

    @Override
    public void dispose() {
        bridge.dispose();
    }

    @Override
    public int getCost() {
        return this.cost;
    }

    
    @Override
    public String getTypeName() {
        return "Bridge3";
    }

    @Override
    public int getMaxDistance() {
        return this.maxDistance;
    }

    @Override
    public int getSpeedLimit() {
        return this.speedLimit;
    }
}