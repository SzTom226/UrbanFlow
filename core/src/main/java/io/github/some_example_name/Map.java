package io.github.some_example_name;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import java.util.Random;
import java.util.ArrayList;

public class Map {
    private Tile[][] tiles;
    private Random rnd = new Random();

    public static final int ROWS = 20;
    public static final int COLS = 20;
    public static final int TILE_SIZE = 50;

    public Map() {
        tiles = new Tile[ROWS][COLS];
        generateRandomMap();
    }

    private void generateRandomMap() {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                tiles[row][col] = new Grass(col, row, true);
            }
        }

        tiles[5][5] = new Water(5, 5, false);
        tiles[5][6] = new Water(6, 5, false);
        tiles[5][7] = new Forest(7, 5, true, 4);
        tiles[6][5] = new Water(5, 6, false);
        tiles[6][6] = new Forest(6, 6, true, 3);
        tiles[6][7] = new Forest(7, 6, true, 2);
        tiles[7][5] = new Forest(5, 7, true, 1);
        tiles[7][6] = new Forest(6, 7, true, 0);
        tiles[10][10] = new Stop(10, 10, true);
        
        // ÚT ÉPÍTÉSE (A koordinátákat következetesen használjuk)
        tiles[4][4] = new Road(4, 4, true, true);
        tiles[5][4] = new Road(4, 5, true, true);
        tiles[6][4] = new Road(4, 6, true, true);
        tiles[7][4] = new Road(4, 7, true, true);
        tiles[8][4] = new Road(4, 8, true, true);
        tiles[9][4] = new Road(4, 9, true, true);
        tiles[9][5] = new Road(5, 9, true, false);
        tiles[9][6] = new Road(6, 9, true, false);
        tiles[9][7] = new Road(7, 9, true, false);
        tiles[9][8] = new Road(8, 9, true, false);
        tiles[9][9] = new Road(9, 9, true, false);
        tiles[9][10] = new Road(10, 9, true, false);
        tiles[9][11] = new Road(11, 9, true, false);
        tiles[8][11] = new Road(11, 8, true, true);
        tiles[7][11] = new Road(11, 7, true, true);
        tiles[6][11] = new Road(11, 6, true, true);
        tiles[5][11] = new Road(11, 5, true, true);
        tiles[4][11] = new Road(11, 4, true, true);
        tiles[4][10] = new Road(10, 4, true, false);
        tiles[4][9] = new Road(9, 4, true, false);
        tiles[4][8] = new Road(8, 4, true, false);
        tiles[4][7] = new Road(7, 4, true, false);
        tiles[4][6] = new Road(6, 4, true, false);
        tiles[4][5] = new Road(5, 4, true, false);
    }

    public void render(SpriteBatch batch, ShapeRenderer shapeRenderer, int offsetX, int offsetY, float tileSize) {
        batch.begin();
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                float screenX = offsetX + col * tileSize;
                float screenY = offsetY + row * tileSize;
                tiles[row][col].render(batch, (int)screenX, (int)screenY, (int)tileSize);
            }
        }
        batch.end();

        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(0, 0, 0, 1);
        for (int i = 0; i <= COLS; i++) {
            float x = offsetX + i * tileSize;
            shapeRenderer.line(x, offsetY, x, offsetY + ROWS * tileSize);
        }
        for (int j = 0; j <= ROWS; j++) {
            float y = offsetY + j * tileSize;
            shapeRenderer.line(offsetX, y, offsetX + COLS * tileSize, y);
        }
        shapeRenderer.end();
    }

    // --- AZ NPC AUTÓ ÚTVONALA ---
    public ArrayList<Vector2> getRoadCoordinates() {
        ArrayList<Vector2> roadPath = new ArrayList<>();
        
        // 1. szakasz: felfelé (bal oldalon)
        roadPath.add(new Vector2(4 * TILE_SIZE, 4 * TILE_SIZE));
        roadPath.add(new Vector2(4 * TILE_SIZE, 5 * TILE_SIZE));
        roadPath.add(new Vector2(4 * TILE_SIZE, 6 * TILE_SIZE));
        roadPath.add(new Vector2(4 * TILE_SIZE, 7 * TILE_SIZE));
        roadPath.add(new Vector2(4 * TILE_SIZE, 8 * TILE_SIZE));
        roadPath.add(new Vector2(4 * TILE_SIZE, 9 * TILE_SIZE));

        // 2. szakasz: jobbra (fent)
        roadPath.add(new Vector2(5 * TILE_SIZE, 9 * TILE_SIZE));
        roadPath.add(new Vector2(6 * TILE_SIZE, 9 * TILE_SIZE));
        roadPath.add(new Vector2(7 * TILE_SIZE, 9 * TILE_SIZE));
        roadPath.add(new Vector2(8 * TILE_SIZE, 9 * TILE_SIZE));
        roadPath.add(new Vector2(9 * TILE_SIZE, 9 * TILE_SIZE));
        roadPath.add(new Vector2(10 * TILE_SIZE, 9 * TILE_SIZE));
        roadPath.add(new Vector2(11 * TILE_SIZE, 9 * TILE_SIZE));

        // 3. szakasz: lefelé (jobb oldalon)
        roadPath.add(new Vector2(11 * TILE_SIZE, 8 * TILE_SIZE));
        roadPath.add(new Vector2(11 * TILE_SIZE, 7 * TILE_SIZE));
        roadPath.add(new Vector2(11 * TILE_SIZE, 6 * TILE_SIZE));
        roadPath.add(new Vector2(11 * TILE_SIZE, 5 * TILE_SIZE));
        roadPath.add(new Vector2(11 * TILE_SIZE, 4 * TILE_SIZE));

        // 4. szakasz: balra vissza (lent)
        roadPath.add(new Vector2(10 * TILE_SIZE, 4 * TILE_SIZE));
        roadPath.add(new Vector2(9 * TILE_SIZE, 4 * TILE_SIZE));
        roadPath.add(new Vector2(8 * TILE_SIZE, 4 * TILE_SIZE));
        roadPath.add(new Vector2(7 * TILE_SIZE, 4 * TILE_SIZE));
        roadPath.add(new Vector2(6 * TILE_SIZE, 4 * TILE_SIZE));
        roadPath.add(new Vector2(5 * TILE_SIZE, 4 * TILE_SIZE));

        return roadPath;
    }

    // ... (ForestSpread, growForest, Spreading, listForestTiles, listAvailableTiles metódusok maradnak)

    public void dispose() {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                tiles[row][col].dispose();
            }
        }
    }
}