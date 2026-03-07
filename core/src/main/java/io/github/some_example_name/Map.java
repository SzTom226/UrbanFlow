package io.github.some_example_name;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

public class Map {
    private Texture grass;

    // grid configuration
    public static final int ROWS = 20;
    public static final int COLS = 20;
    public static final int TILE_SIZE = 32; // pixels per cell, adjust as needed

    public Map() {
        // A kép betöltése az assets mappából
        grass = new Texture("grass.png");
    }

    /**
     * Render the entire map: grass tiles and separating grid lines.
     * The method takes a SpriteBatch for the textures and a ShapeRenderer
     * for drawing the grid lines. Offsets allow you to position the map.
     */
    public void render(SpriteBatch batch, ShapeRenderer shapeRenderer, int offsetX, int offsetY) {
        // draw all tiles
        batch.begin();
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                batch.draw(grass,
                        offsetX + col * TILE_SIZE,
                        offsetY + row * TILE_SIZE,
                        TILE_SIZE,
                        TILE_SIZE);
            }
        }
        batch.end();

        // draw grid lines on top
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(0, 0, 0, 1); // black lines
        // vertical lines
        for (int i = 0; i <= COLS; i++) {
            float x = offsetX + i * TILE_SIZE;
            shapeRenderer.line(x, offsetY, x, offsetY + ROWS * TILE_SIZE);
        }
        // horizontal lines
        for (int j = 0; j <= ROWS; j++) {
            float y = offsetY + j * TILE_SIZE;
            shapeRenderer.line(offsetX, y, offsetX + COLS * TILE_SIZE, y);
        }
        shapeRenderer.end();
    }

    public void dispose() {
        grass.dispose(); // fontos a memória felszabadítás
    }
}
