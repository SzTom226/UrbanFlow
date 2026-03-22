package io.github.some_example_name;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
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
        tiles[4][4] = new Road(4, 4, true, true);
        tiles[5][4] = new Road(5, 4, true, true);
        tiles[6][4] = new Road(6, 4, true, true);
        tiles[7][4] = new Road(7, 4, true, true);
        tiles[8][4] = new Road(8, 4, true, true);
        tiles[9][4] = new Road(9, 4, true, true);
        tiles[9][5] = new Road(9, 5, true, false);
        tiles[9][6] = new Road(9, 6, true, false);
        tiles[9][7] = new Road(9, 7, true, false);
        tiles[9][8] = new Road(9, 8, true, false);
        tiles[9][9] = new Road(9, 9, true, false);
        tiles[9][10] = new Road(9, 10, true, false);
        tiles[9][11] = new Road(9, 11, true, false);
        tiles[8][11] = new Road(8, 11, true, true);
        tiles[7][11] = new Road(7, 11, true, true);
        tiles[6][11] = new Road(6, 11, true, true);
        tiles[5][11] = new Road(5, 11, true, true);
        tiles[4][11] = new Road(4, 11, true, true);
        tiles[4][10] = new Road(4, 10, true, false);
        tiles[4][9] = new Road(4, 9, true, false);
        tiles[4][8] = new Road(4, 8, true, false);
        tiles[4][7] = new Road(4, 7, true, false);
        tiles[4][6] = new Road(4, 6, true, false);
        tiles[4][5] = new Road(4, 5, true, false);
    }

    /**
     * Render the entire map: tiles and separating grid lines.
     * The method takes a SpriteBatch for the textures and a ShapeRenderer
     * for drawing the grid lines. Offsets allow you to position the map.
     */
    public void render(SpriteBatch batch, ShapeRenderer shapeRenderer, int offsetX, int offsetY, float tileSize) {
        // draw all tiles
        batch.begin();
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                float screenX = offsetX + col * tileSize;
                float screenY = offsetY + row * tileSize;
                tiles[row][col].render(batch, (int)screenX, (int)screenY, (int)tileSize);
            }
        }
        batch.end();

        // draw grid lines on top
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(0, 0, 0, 1); // black lines
        // vertical lines
        for (int i = 0; i <= COLS; i++) {
            float x = offsetX + i * tileSize;
            shapeRenderer.line(x, offsetY, x, offsetY + ROWS * tileSize);
        }
        // horizontal lines
        for (int j = 0; j <= ROWS; j++) {
            float y = offsetY + j * tileSize;
            shapeRenderer.line(offsetX, y, offsetX + COLS * tileSize, y);
        }
        shapeRenderer.end();
    }

    public void ForestSpread() {
        ArrayList<Forest> forestTiles = listForestTiles();
        if (forestTiles.isEmpty()) return;
        
        int rndForest = rnd.nextInt(forestTiles.size());
        Forest chosenTile = forestTiles.get(rndForest);

        ArrayList<Tile> availableTiles = this.listAvailableTiles(chosenTile);
        this.Spreading(availableTiles);
    }

    public void placeTile(int col, int row, Tile tile) {
        if (col < 0 || col >= COLS || row < 0 || row >= ROWS) return;
        tiles[row][col].dispose();
        tiles[row][col] = tile;
    }

    public void growForest() {
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS; j++) {
                if (tiles[i][j] instanceof Forest) {
                    Forest f = (Forest)tiles[i][j];
                    f.grow();
                }
            }
        }
    }

    private void Spreading(ArrayList<Tile> availableTiles) {
        if (availableTiles.isEmpty()) return;

        int rndNum = rnd.nextInt(availableTiles.size());

        Tile chosen = availableTiles.get(rndNum);
        Forest newForest = new Forest(chosen.x, chosen.y, true, 1);
        tiles[chosen.y][chosen.x] = newForest;
    }

    private ArrayList<Forest> listForestTiles() {
        ArrayList<Forest> forestTiles = new ArrayList<>();
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                if (tiles[row][col] instanceof Forest) {
                    Forest f = (Forest)tiles[row][col];
                    if (f.getNumberOfTrees() >= 3) {
                        forestTiles.add(f);
                    }
                }
            }
        }
        return forestTiles;
    }

    private ArrayList<Tile> listAvailableTiles(Forest forest) {
        ArrayList<Tile> available = new ArrayList<>();
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                if (i == 0 && j == 0) continue;
                int actCol = forest.x + i;
                int actRow = forest.y + j;
                if (actCol >= 0 && actCol < COLS && actRow >=0 && actRow < ROWS) {
                    if (tiles[actRow][actCol] instanceof Grass) {
                        available.add(tiles[actRow][actCol]);
                    }
                }
            }
        }
        return available;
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