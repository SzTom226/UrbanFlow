package io.github.some_example_name;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;

import java.util.Random;
import java.util.ArrayList;

public class Map {
    private Tile[][] tiles;
    private Random rnd = new Random();

    // Időzítő az erdőterjedéshez
    private float forestTimer = 0;
    private final float FOREST_TICK_TIME = 2.0f; // 2 másodpercenként próbál terjedni

    public static final int ROWS = 25;
    public static final int COLS = 25;
    public static final int TILE_SIZE = 50;
    private GameState gameState;

    public Map() {
        tiles = new Tile[ROWS][COLS];
        generateRandomMap();
        this.gameState = GameState.RUNNING;
    }

    public void StopMap(){
        this.gameState = GameState.PAUSED;
        System.out.println("A map le lett allitva");
    }

    public void resumeMap(){
        this.gameState = GameState.RUNNING;
        System.out.println("A map el lett inditva");
    }

    // Frissítés a játék logikájához (idő-függő erdőterjedés)
    // delta paraméter: módosított delta, amely már tartalmazza a sebességszorzót
    public void update(float delta) {
        forestTimer += delta;
        if (forestTimer >= FOREST_TICK_TIME && this.gameState == GameState.RUNNING) {
            growForest();
            ForestSpread();
            forestTimer = 0;
        }
    }


    public Tile getTile(int col, int row){
        return this.tiles[col][row];
    }

    
    // Frissítés a játék logikájához (idő-függő erdőterjedés)
    // delta paraméter: módosított delta, amely már tartalmazza a sebességszorzót
    public void update(float delta) {
        forestTimer += delta;
        if (forestTimer >= FOREST_TICK_TIME && this.gameState == GameState.RUNNING) {
            growForest();
            ForestSpread();
            forestTimer = 0;
        }
    }

    public void clampCamera(OrthographicCamera camera) {
        float viewportWidth = camera.viewportWidth * camera.zoom;
        float viewportHeight = camera.viewportHeight * camera.zoom;

        float mapWidth = COLS * TILE_SIZE;
        float mapHeight = ROWS * TILE_SIZE;

        if (mapWidth < viewportWidth) {
            camera.position.x = mapWidth / 2f;
        } else {
            camera.position.x = MathUtils.clamp(camera.position.x, viewportWidth / 2f, mapWidth - viewportWidth / 2f);
        }

        if (mapHeight < viewportHeight) {
            camera.position.y = mapHeight / 2f;
        } else {
            camera.position.y = MathUtils.clamp(camera.position.y, viewportHeight / 2f, mapHeight - viewportHeight / 2f);
        }

        camera.update();
    }



    private void generateRandomMap() {
        Texture grass = new Texture("grass.png");
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                tiles[row][col] = new Grass(col, row, true, Direction.NORTH, grass);
            }
        }

        // Kezdő objektumok elhelyezése
        tiles[5][5] = new Water(5, 5, false, Direction.NORTH);
        tiles[5][6] = new Water(6, 5, false, Direction.NORTH);
        tiles[5][7] = new Forest(7, 5, true, 4, Direction.NORTH);
        tiles[6][5] = new Water(5, 6, false, Direction.NORTH);
        tiles[6][6] = new Forest(6, 6, true, 3, Direction.NORTH);
        tiles[6][7] = new Forest(7, 6, true, 2, Direction.NORTH);
        tiles[7][5] = new Forest(5, 7, true, 1, Direction.NORTH);
        tiles[7][6] = new Forest(6, 7, true, 1, Direction.NORTH);
        tiles[10][10] = new Stop(10, 10, true, Direction.NORTH);
        
        // Utak generálása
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

    private void addPathPoint(ArrayList<Vector2> path, int col, int row) {
        float centerX = col * TILE_SIZE + TILE_SIZE/4f;
        float centerY = row * TILE_SIZE + TILE_SIZE/4f;
        path.add(new Vector2(centerX, centerY));
    }

    public void render(SpriteBatch batch, ShapeRenderer shapeRenderer, OrthographicCamera camera, float tileSize) {
        clampCamera(camera);
        
        batch.setProjectionMatrix(camera.combined);
        shapeRenderer.setProjectionMatrix(camera.combined);

        batch.begin();
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                float screenX = col * tileSize;
                float screenY = row * tileSize;
                tiles[row][col].render(batch, (int)screenX, (int)screenY, (int)tileSize);
            }
        }
        batch.end();

        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(0, 0, 0, 1);
        for (int i = 0; i <= COLS; i++) {
            float x = i * tileSize;
            shapeRenderer.line(x, 0, x, ROWS * tileSize);
        }
        for (int j = 0; j <= ROWS; j++) {
            float y = j * tileSize;
            shapeRenderer.line(0, y, COLS * tileSize, y);
        }
        shapeRenderer.end();
    }

    public void ForestSpread() {
        ArrayList<Forest> forestTiles = listForestTiles();
        if (forestTiles.isEmpty()) return;
        
        // Ahhoz, hogy valóban történjen valami, végigpróbáljuk az erdőket
        // amíg nem találunk olyat, ami tud terjedni
        java.util.Collections.shuffle(forestTiles); 
        
        for (Forest chosenTile : forestTiles) {
            ArrayList<Tile> availableTiles = this.listAvailableTiles(chosenTile);
            if (!availableTiles.isEmpty()) {
                this.Spreading(availableTiles);
                break; // Csak egy terjedés körönként
            }
        }
    }

    public void placeTile(int col, int row, Tile tile) {
        if (col < 0 || col >= COLS || row < 0 || row >= ROWS) return;
        //tiles[row][col].dispose();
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
        int[][] neighbours = {{col, row + 1}, {col, row - 1}, {col - 1, row}, {col + 1, row}};
        for (int[] n : neighbours) {
            int nCol = n[0]; int nRow = n[1];
            if (nCol < 0 || nCol >= COLS || nRow < 0 || nRow >= ROWS) continue;
            if (tiles[nRow][nCol] instanceof Road) return true;
        }
        return false;
    }

    public boolean hasBridgeNeighbour(int col, int row) {
        int[][] neighbours = {{col, row + 1}, {col, row - 1}, {col - 1, row}, {col + 1, row}};
        for (int[] n : neighbours) {
            int nCol = n[0]; int nRow = n[1];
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
            return forest.getNumberOfTrees() * 100;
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

    // --- SPREADING ALGORITMUS (VÁLTOZATLAN) ---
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
                    if (f.getNumberOfTrees() >= 3) forestTiles.add(f);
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
                    if (tiles[actRow][actCol] instanceof Grass) available.add(tiles[actRow][actCol]);
                }
            }
        }
        return available;
    }

    public void dispose() {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                tiles[row][col].dispose();
            }
        }
    }

    public void renderMinimap(SpriteBatch batch, float tileSize, float offsetX, float offsetY) {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                // Itt minden tile-t kirajzolunk az egész térképről
                tiles[row][col].render(batch, (int)(offsetX + col * tileSize), (int)(offsetY + row * tileSize), (int)tileSize);
            }
        }
    }

    public void renderVisibleAreaToMinimap(SpriteBatch batch, OrthographicCamera camera, float miniTileSize, float offX, float offY, float miniW, float miniH) {
        // Látható tartomány meghatározása világkoordinátákban
        float viewportW = camera.viewportWidth * camera.zoom;
        float viewportH = camera.viewportHeight * camera.zoom;
        float camLeft = camera.position.x - viewportW / 2f;
        float camBottom = camera.position.y - viewportH / 2f;

        // Indexek kiszámítása (mettől meddig tart a látómező)
        int startCol = (int)(camLeft / TILE_SIZE);
        int startRow = (int)(camBottom / TILE_SIZE);
        int endCol = startCol + (int)(viewportW / TILE_SIZE) + 2;
        int endRow = startRow + (int)(viewportH / TILE_SIZE) + 2;

        // Határok ellenőrzése
        startCol = Math.max(0, startCol);
        startRow = Math.max(0, startRow);
        endCol = Math.min(COLS, endCol);
        endRow = Math.min(ROWS, endRow);

        for (int row = startRow; row < endRow; row++) {
            for (int col = startCol; col < endCol; col++) {
                // Relatív pozíció kiszámítása a minimap bal alsó sarkához képest
                float drawX = offX + (col * TILE_SIZE - camLeft) * (miniTileSize / TILE_SIZE);
                float drawY = offY + (row * TILE_SIZE - camBottom) * (miniTileSize / TILE_SIZE);
                
                // Csak a minimap ablakon belül rajzolunk
                if (drawX >= offX - miniTileSize && drawX < offX + miniW && 
                    drawY >= offY - miniTileSize && drawY < offY + miniH) {
                    tiles[row][col].render(batch, (int)drawX, (int)drawY, (int)miniTileSize);
                }
            }
        }
    }

    public Tile[][] getAllTiles(){
        return this.tiles;
    }
}