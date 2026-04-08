package io.github.some_example_name;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public abstract class Tile {
    // UML szerint kell ide egy Images[][] timeOfDay
    protected int x;
    protected int y;
    protected boolean editable;
    protected Direction direction;
    private static final int cost = 0;

    public Tile(int x, int y, boolean editable, Direction dir) {
        this.x = x;
        this.y = y;
        this.editable = editable;
        this.direction = dir;
    }

    public abstract String getTypeName();

    /**
     * Render this tile at the given screen position with the specified tile size.
     */
    public abstract void render(SpriteBatch batch, int screenX, int screenY, int tileSize);

    /**
     * Clean up resources (textures, etc.).
     */
    public abstract void dispose();

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public boolean isEditable() {
        return editable;
    }

    public Direction getDirection() {
        return direction;
    }

    public abstract int getCost();
}