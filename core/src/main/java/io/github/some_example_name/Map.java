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

    public static final int ROWS = 40;
    public static final int COLS = 40;
    public static final int TILE_SIZE = 30;
    private GameState gameState;

    public Map() {
        tiles = new Tile[ROWS][COLS];
        Road.loadTextures();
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
        Texture grassTex = new Texture("grass.png");
        Texture mineTex = new Texture("mine.png");
        Texture factoryTex = new Texture("factory.png");
        Texture farmTex = new Texture("farm.png");
        Texture roadTex = new Texture("road.png");
        // 1. Alapozás: Minden fű
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                tiles[row][col] = new Grass(col, row, true, Direction.NORTH, grassTex);
            }
        }

        // 2. A DUNA (Északról délre, Budapestnél töréssel)
        for (int r = 0; r < ROWS; r++) {
            int c = (r < 15) ? 18 : 20; // Északon a 18. oszlop, délebbre a 20.
            tiles[r][c] = new Water(c, r, false, Direction.NORTH);
            tiles[r][c+1] = new Water(c+1, r, false, Direction.NORTH);
        }

        // 3. TISZA (Keleten kanyargó folyó)
        for (int r = 0; r < ROWS; r++) {
            int c = 30 + (int)(Math.sin(r * 0.3f) * 2); 
            tiles[r][c] = new Water(c, r, false, Direction.NORTH);
        }

        // 4. BALATON (Nagyobb kiterjedésben)
        for (int r = 22; r <= 26; r++) {
            for (int c = 6; c <= 14; c++) {
                tiles[r][c] = new Water(c, r, false, Direction.NORTH);
            }
        }

        // 5. IPARI ZÓNÁK (Mine, Factory)
        // Északi bányák (Miskolc környéke)
        tiles[5][32] = new Mine(32, 5, true, Direction.NORTH, mineTex);
        tiles[6][33] = new Mine(33, 6, true, Direction.NORTH, mineTex);
        tiles[5][34] = new Factory(34, 5, true, Direction.NORTH, factoryTex); // Acélmű
        
        // Dunántúli ipar (Győr/Fehérvár)
        tiles[12][8] = new Factory(8, 12, true, Direction.NORTH, factoryTex);
        tiles[14][10] = new Factory(10, 14, true, Direction.NORTH, factoryTex);

        // 6. MEZŐGAZDASÁG (Farm - Alföld)
        for (int r = 20; r < 35; r += 4) {
            for (int c = 22; c < 38; c += 5) {
                tiles[r][c] = new Farm(c, r, true, Direction.NORTH, farmTex);
            }
        }

        // 7. ERDŐK (Bükk, Bakony)
        for (int i = 0; i < 15; i++) {
            int bakony_Y = 5 + rnd.nextInt(5);
            int bakony_X = 25 + rnd.nextInt(8);
            int bukk_Y = 15 + rnd.nextInt(6);
            int bukk_X = 5 + rnd.nextInt(6);
            
            tiles[bakony_Y][bakony_X] = new Forest(bakony_X, bakony_Y, true, 5, Direction.NORTH);
            tiles[bukk_Y][bukk_X] = new Forest(bukk_X, bukk_Y, true, 5, Direction.NORTH);
        }

        // 8. ÚTHÁLÓZAT ÉS HIDAK
        // M0-ás körgyűrű szerű központ (Budapestnél)
        int bpRow = 15;
        int bpCol = 18;
        for (int c = 12; c <= 26; c++) {
            if (c == 18 || c == 19 || c == 20 || c == 21) {
                tiles[bpRow][c] = new BridgeType3(c, bpRow, true, Direction.NORTH); // HÍD a Dunán
            } else {
                tiles[bpRow][c] = new Road(c, bpRow, true, Direction.EAST, roadTex);
            }
        }
        
        // Függőleges főút (M5/M6 vonal)
        for (int r = 5; r < 35; r++) {
            if (tiles[r][15] instanceof Grass) {
                tiles[r][15] = new Road(15, r, true, Direction.NORTH, roadTex);
            }
        }

        // 9. GARÁZSOK ÉS MEGÁLLÓK
        tiles[15][12] = new Garage(12, 15, false, Direction.EAST); // Nyugati garázs
        tiles[15][26] = new Garage(26, 15, false, Direction.WEST); // Keleti garázs
        
        tiles[15][14] = new Stop(14, 15, true, Direction.NORTH);   // Budai megálló
        tiles[15][23] = new Stop(23, 15, true, Direction.NORTH);   // Pesti megálló
        
        tiles[35][15] = new Stop(15, 35, true, Direction.NORTH);   // Déli megálló
        tiles[5][15] = new Stop(15, 5, true, Direction.NORTH);     // Északi megálló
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
        tiles[row][col] = tile;

        // Az újonnan lerakott tile és 4 szomszédja frissül
        updateRoadVariant(col, row);
        updateRoadVariant(col, row + 1);
        updateRoadVariant(col, row - 1);
        updateRoadVariant(col + 1, row);
        updateRoadVariant(col - 1, row);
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
                if (!hasBridgeNeighbour(col, row) && !hasRoadNeighbour(col, row)) return false;

                // Ha van szomszédos híd, de nem ugyanolyan típusú, tiltjuk
                if (hasBridgeNeighbour(col, row) && !hasSameBridgeTypeNeighbour(col, row, mode)) return false;

                // Maximális hossz ellenőrzése
                int maxDist = (mode == PlacementMode.BRIDGE1) ? 3
                            : (mode == PlacementMode.BRIDGE2) ? 7
                            : 15;
                return countConnectedBridges(col, row, mode) < maxDist;
            default:
                return false;
        }
    }

    private void updateRoadVariant(int col, int row) {
        if (col < 0 || col >= COLS || row < 0 || row >= ROWS) return;
        if (!(tiles[row][col] instanceof Road)) return;

        Road road = (Road) tiles[row][col];

        boolean north = isRoadOrBridge(col, row + 1);
        boolean south = isRoadOrBridge(col, row - 1);
        boolean east  = isRoadOrBridge(col + 1, row);
        boolean west  = isRoadOrBridge(col - 1, row);

        int connections = (north ? 1 : 0) + (south ? 1 : 0)
                        + (east  ? 1 : 0) + (west  ? 1 : 0);

        RoadVariant variant;
        Direction dir;

        switch (connections) {
            case 4:
                variant = RoadVariant.CROSS;
                dir = Direction.NORTH;
                break;

            case 3:
                variant = RoadVariant.T_JUNCTION;
                if      (!north) dir = Direction.NORTH;
                else if (!east)  dir = Direction.WEST;
                else if (!south) dir = Direction.SOUTH;
                else             dir = Direction.EAST;
                break;

            case 2:
                if (north && south) {
                    variant = RoadVariant.STRAIGHT; dir = Direction.NORTH;
                } else if (east && west) {
                    variant = RoadVariant.STRAIGHT; dir = Direction.EAST;
                } else if (north && east) {
                    variant = RoadVariant.TURN; dir = Direction.EAST;
                } else if (east && south) {
                    variant = RoadVariant.TURN; dir = Direction.NORTH;
                } else if (south && west) {
                    variant = RoadVariant.TURN; dir = Direction.WEST;
                } else if (west && north) {
                    variant = RoadVariant.TURN; dir = Direction.SOUTH;
                } else if (north && west) {
                    variant = RoadVariant.TURN; dir = Direction.EAST;
                } else if (west && south) {
                    variant = RoadVariant.TURN; dir = Direction.EAST;
                } else if (south && east) {
                    variant = RoadVariant.TURN; dir = Direction.NORTH;
                } else {
                    variant = RoadVariant.TURN; dir = Direction.WEST;
                }
                break;

            default:
                variant = RoadVariant.STRAIGHT;
                dir = road.getDirection();
                break;
        }

        road.updateVariant(variant, dir);
    }

    private boolean isRoadOrBridge(int col, int row) {
        if (col < 0 || col >= COLS || row < 0 || row >= ROWS) return false;
        return tiles[row][col] instanceof RoadType;
    }

    public int countConnectedBridges(int col, int row, PlacementMode mode) {
        // Meghatározzuk a lerakandó híd típusát
        Class<? extends Bridge> bridgeClass;
        if (mode == PlacementMode.BRIDGE1) bridgeClass = BridgeType1.class;
        else if (mode == PlacementMode.BRIDGE2) bridgeClass = BridgeType2.class;
        else bridgeClass = BridgeType3.class;

        int count = 0;
        int[][] directions = {{0, 1}, {0, -1}, {1, 0}, {-1, 0}};
        for (int[] dir : directions) {
            int c = col + dir[0];
            int r = row + dir[1];
            while (c >= 0 && c < COLS && r >= 0 && r < ROWS) {
                Tile t = tiles[r][c];
                if (bridgeClass.isInstance(t)) {
                    // Csak az azonos típusú hidakat számoljuk
                    count++;
                    c += dir[0];
                    r += dir[1];
                } else {
                    break;
                }
            }
        }
        return count;
    }

    public boolean hasSameBridgeTypeNeighbour(int col, int row, PlacementMode mode) {
        Class<? extends Bridge> bridgeClass;
        if (mode == PlacementMode.BRIDGE1) bridgeClass = BridgeType1.class;
        else if (mode == PlacementMode.BRIDGE2) bridgeClass = BridgeType2.class;
        else bridgeClass = BridgeType3.class;

        int[][] neighbours = {{col, row + 1}, {col, row - 1}, {col - 1, row}, {col + 1, row}};
        for (int[] n : neighbours) {
            int nCol = n[0]; int nRow = n[1];
            if (nCol < 0 || nCol >= COLS || nRow < 0 || nRow >= ROWS) continue;
            if (bridgeClass.isInstance(tiles[nRow][nCol])) return true;
        }
        return false;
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
        Road.disposeTextures();
        for (int row = 0; row < ROWS; row++)
            for (int col = 0; col < COLS; col++)
                tiles[row][col].dispose();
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