package io.github.some_example_name;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import java.util.Random;

public class Map {
    private Tile[][] tiles;

    public static final int ROWS = 20;
    public static final int COLS = 20;
    public static final int TILE_SIZE = 50;

    public Map() {
        tiles = new Tile[ROWS][COLS];
        generateRandomMap();
    }

    private void generateRandomMap() {
        Random random = new Random();
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                if (random.nextBoolean()) {
                    tiles[row][col] = new Grass(col, row, true);
                } else {
                    tiles[row][col] = new Road(col, row, true);
                }
            }
        }
    }

    /**
     * Render the entire map: tiles and separating grid lines.
     * The method takes a SpriteBatch for the textures and a ShapeRenderer
     * for drawing the grid lines. Offsets allow you to position the map.
     */
    public void render(SpriteBatch batch, ShapeRenderer shapeRenderer, int offsetX, int offsetY) {
        // draw all tiles
        batch.begin();
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                int screenX = offsetX + col * TILE_SIZE;
                int screenY = offsetY + row * TILE_SIZE;
                tiles[row][col].render(batch, screenX, screenY, TILE_SIZE);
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
        // dispose all tiles
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                tiles[row][col].dispose();
            }
        }
    }
}

