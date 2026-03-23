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
                tiles[row][col] = new Grass(col, row, true, Direction.NORTH);
                
            }
        }

        tiles[5][5] = new Water(5, 5, false, Direction.NORTH);
        tiles[5][6] = new Water(6, 5, false, Direction.NORTH);
        tiles[5][7] = new Forest(7, 5, true, 4, Direction.NORTH);
        tiles[6][5] = new Water(5, 6, false, Direction.NORTH);
        tiles[6][6] = new Forest(6, 6, true, 3, Direction.NORTH);
        tiles[6][7] = new Forest(7, 6, true, 2, Direction.NORTH);
        tiles[7][5] = new Forest(5, 7, true, 1, Direction.NORTH);
        tiles[7][6] = new Forest(6, 7, true, 1, Direction.NORTH);
        tiles[10][10] = new Stop(10, 10, true, Direction.NORTH);
        tiles[4][4] = new Road(4, 4, true, Direction.NORTH);
        tiles[5][4] = new Road(5, 4, true, Direction.NORTH);
        tiles[6][4] = new Road(6, 4, true, Direction.NORTH);
        tiles[7][4] = new Road(7, 4, true, Direction.NORTH);
        tiles[8][4] = new Road(8, 4, true, Direction.NORTH);
        tiles[9][4] = new Road(9, 4, true, Direction.NORTH);
        tiles[9][5] = new Road(9, 5, true, Direction.EAST);
        tiles[9][6] = new Road(9, 6, true, Direction.EAST);
        tiles[9][7] = new Road(9, 7, true, Direction.EAST);
        tiles[9][8] = new Road(9, 8, true, Direction.EAST);
        tiles[9][9] = new Road(9, 9, true, Direction.EAST);
        tiles[9][10] = new Road(9, 10, true, Direction.EAST);
        tiles[9][11] = new Road(9, 11, true, Direction.EAST);
        tiles[8][11] = new Road(8, 11, true, Direction.NORTH);
        tiles[7][11] = new Road(7, 11, true, Direction.NORTH);
        tiles[6][11] = new Road(6, 11, true, Direction.NORTH);
        tiles[5][11] = new Road(5, 11, true, Direction.NORTH);
        tiles[4][11] = new Road(4, 11, true, Direction.NORTH);
        tiles[4][10] = new Road(4, 10, true, Direction.EAST);
        tiles[4][9] = new Road(4, 9, true, Direction.EAST);
        tiles[4][8] = new Road(4, 8, true, Direction.EAST);
        tiles[4][7] = new Road(4, 7, true, Direction.EAST);
        tiles[4][6] = new Road(4, 6, true, Direction.EAST);
        tiles[4][5] = new Road(4, 5, true, Direction.EAST);

        tiles[11][4] = new Garage(11, 4, false, Direction.NORTH);
        tiles[10][4] = new Road(10, 4, true, Direction.NORTH);
        tiles[7][3] = new Stop(7, 3, false, Direction.EAST);
        tiles[3][7] = new Stop(3, 7, false, Direction.NORTH);
    }

    public ArrayList<Vector2> getCustomBusPath() {
        ArrayList<Vector2> path = new ArrayList<>();
        
        // Ide írd a pontos koordinátákat (oszlop, sor) sorrendben!
        // Példa: elindul a garázstól, megy a megállóig, majd körbe
        addPathPoint(path, 4, 9);
        addPathPoint(path, 4, 8);
        addPathPoint(path, 4, 7);
        addPathPoint(path, 4, 6);
        addPathPoint(path, 4, 5);
        addPathPoint(path, 4, 4);
        addPathPoint(path, 5, 4);
        addPathPoint(path, 6, 4);
        addPathPoint(path, 7, 4);
        addPathPoint(path, 8, 4);
        addPathPoint(path, 9, 4);
        addPathPoint(path, 10, 4);
        addPathPoint(path, 11, 4);
        addPathPoint(path, 11, 5);
        addPathPoint(path, 11, 6);
        addPathPoint(path, 11, 7);
        addPathPoint(path, 11, 8);
        addPathPoint(path, 11, 9);
        addPathPoint(path, 10, 9);
        addPathPoint(path, 9, 9);
        addPathPoint(path, 8, 9);
        addPathPoint(path, 7, 9);
        addPathPoint(path, 6, 9);
        addPathPoint(path, 5, 9);
        addPathPoint(path, 4, 9);

        return path;
    }

    // Segédmetódus, hogy ne kelljen mindig kiírni a TILE_SIZE-t
    // Map.java fájlban módosítsd ezt a metódust:
    private void addPathPoint(ArrayList<Vector2> path, int col, int row) {
        // A col * TILE_SIZE a bal szél, ehhez adjuk hozzá a méret felét
        // A row * TILE_SIZE az alja, ehhez is adjuk hozzá a méret felét
        float centerX = col * TILE_SIZE + TILE_SIZE/4f;
        float centerY = row * TILE_SIZE + TILE_SIZE/4f;
        
        path.add(new Vector2(centerX, centerY));
    }

    /**
     * Render the entire map: tiles and separating grid lines.
     * The method takes a SpriteBatch for the textures and a ShapeRenderer
     * for drawing the grid lines. Offsets allow you to position the map.
     */
    public void render(SpriteBatch batch, ShapeRenderer shapeRenderer, int offsetX, int offsetY, float tileSize) {
        // 1. Csempék rajzolása
        batch.begin();
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                float screenX = offsetX + col * tileSize;
                float screenY = offsetY + row * tileSize;
                tiles[row][col].render(batch, (int)screenX, (int)screenY, (int)tileSize);
            }
        }
        batch.end();

        // 2. Rács rajzolása
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(0, 0, 0, 1);
        
        // Függőleges vonalak - a tileSize-t kell használni a végpontnál is!
        for (int i = 0; i <= COLS; i++) {
            float x = offsetX + i * tileSize;
            shapeRenderer.line(x, offsetY, x, offsetY + ROWS * tileSize);
        }
        // Vízszintes vonalak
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

    public boolean canPlaceTile(int col, int row, PlacementMode mode) {
        if (col < 0 || col >= COLS || row < 0 || row >= ROWS) return false;

        Tile current = tiles[row][col];

        switch (mode) {
            case ROAD:
            case STOP:
            case GARAGE:
                if (!(current instanceof Grass || current instanceof Forest)) return false;
                return hasRoadNeighbour(col, row);
            case BRIDGE1:
            case BRIDGE2:
            case BRIDGE3:
                if (!(current instanceof Water)) return false;
                return hasBridgeNeighbour(col, row) || hasRoadNeighbour(col, row);
            default:
                return false;
        }
    }

    public boolean hasRoadNeighbour(int col, int row) {
        int[][] neighbours = {
            {col, row + 1},
            {col, row - 1},
            {col - 1, row},
            {col + 1, row}
        };

        for (int[] n : neighbours) {
            int nCol = n[0];
            int nRow = n[1];
            if (nCol < 0 || nCol >= COLS || nRow < 0 || nRow >= ROWS) continue;
            if (tiles[nRow][nCol] instanceof Road) return true;
        }
        return false;
    }

    public boolean hasBridgeNeighbour(int col, int row) {
        int[][] neighbours = {
            {col, row + 1},
            {col, row - 1},
            {col - 1, row},
            {col + 1, row}
        };

        for (int[] n : neighbours) {
            int nCol = n[0];
            int nRow = n[1];
            if (nCol < 0 || nCol >= COLS || nRow < 0 || nRow >= ROWS) continue;
            if (tiles[nRow][nCol] instanceof Bridge) return true;
        }
        return false;
    }

    public int getDeforestationCost(int col, int row) {
        if (col < 0 || col >= COLS || row < 0 || row >= ROWS) return 0;
        Tile current = tiles[row][col];
        if (current instanceof Forest) {
            Forest forest = (Forest) current;
            return forest.getNumberOfTrees() * 100; // 100 per fa
        }
        return 0;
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
        Forest newForest = new Forest(chosen.x, chosen.y, true, 1, Direction.EAST);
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