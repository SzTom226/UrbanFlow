package io.github.some_example_name;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import io.github.some_example_name.VehicleType.Car;

import java.util.Random;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Queue;


public class Map {
    private Tile[][] tiles;
    private Random rnd = new Random();

    // Időzítő az erdőterjedéshez és a városfejlődéshez
    private float forestTimer = 0;
    private final float FOREST_TICK_TIME = 2.0f; // 2 másodpercenként próbál terjedni
    private float cityTimer = 0;
    private final float CITY_TICK_TIME = 2.0f; // 2 másodpercenként próbál terjeszkedni
    private GameState gameState;
    public static final int TILE_SIZE = 30;
    private ArrayList<Car> npcCars = new ArrayList<>();
    
    public static final int ROWS = 40;
    public static final int COLS = 40;
    private static final int NPC_CAR_COUNT = 5;
    private static final float LANE_OFFSET = TILE_SIZE / 4f;

    private static class Node {
        int x;
        int y;
        Node parent;
        Node(int x, int y, Node parent) {
            this.x = x;
            this.y = y;
            this.parent = parent;
        }
    }

    public Map() {
        tiles = new Tile[ROWS][COLS];
        Road.loadTextures();
        generateRandomMap();
        updateAllRoadVariants();
        spawnNpcCars();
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
        if (this.gameState != GameState.RUNNING) return;

        forestTimer += delta;
        cityTimer += delta;

        if (forestTimer >= FOREST_TICK_TIME) {
            growForest();
            ForestSpread();
            forestTimer = 0;
        }

        if (cityTimer >= CITY_TICK_TIME) {
            CitySpread();
            cityTimer = 0;
        }

        for (Car car : npcCars) {
            car.update(delta);
        }
    }


    public Tile getTile(int col, int row){
        return this.tiles[col][row];
    }

    public Tile getRandomFactory() {
        ArrayList<Tile> factories = new ArrayList<>();
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                if (tiles[row][col] instanceof Factory) {
                    factories.add(tiles[row][col]);
                }
            }
        }
        if (factories.isEmpty()) return null;
        return factories.get(rnd.nextInt(factories.size()));
    }

    public ArrayList<City> getCities() {
        ArrayList<City> cities = new ArrayList<>();
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                if (tiles[row][col] instanceof City) {
                    cities.add((City) tiles[row][col]);
                }
            }
        }
        return cities;
    }

    public Factory getNearestFactory(Tile target) {
        Factory nearest = null;
        int bestDistance = Integer.MAX_VALUE;
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                if (tiles[row][col] instanceof Factory) {
                    int distance = Math.abs(col - target.getX()) + Math.abs(row - target.getY());
                    if (distance < bestDistance) {
                        bestDistance = distance;
                        nearest = (Factory) tiles[row][col];
                    }
                }
            }
        }
        return nearest;
    }

    public ArrayList<Vector2> buildPathBetween(Tile from, Tile to) {
        ArrayList<Vector2> route = new ArrayList<>();
        if (from == null || to == null) return route;

        // 1. BFS útvonal tile-szinten (változatlan)
        boolean[][] visited = new boolean[ROWS][COLS];
        Queue<Node> queue = new LinkedList<>();
        visited[from.getY()][from.getX()] = true;
        queue.add(new Node(from.getX(), from.getY(), null));

        Node found = null;
        int[][] deltas = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        while (!queue.isEmpty()) {
            Node node = queue.poll();
            if (node.x == to.getX() && node.y == to.getY()) {
                found = node;
                break;
            }
            for (int[] delta : deltas) {
                int nx = node.x + delta[0];
                int ny = node.y + delta[1];
                if (nx < 0 || ny < 0 || nx >= COLS || ny >= ROWS) continue;
                if (visited[ny][nx]) continue;
                Tile tile = tiles[ny][nx];
                if (!(tile instanceof Road || tile instanceof Bridge || tile == to)) continue;
                visited[ny][nx] = true;
                queue.add(new Node(nx, ny, node));
            }
        }

        if (found == null) return route;

        // 2. Útvonal visszafejtése
        LinkedList<Node> nodePath = new LinkedList<>();
        Node current = found;
        while (current != null) {
            nodePath.addFirst(current);
            current = current.parent;
        }

        // 3. Sávos waypoint-ok generálása
        for (int i = 0; i < nodePath.size(); i++) {
            Node node = nodePath.get(i);
            
            // Haladási irány meghatározása
            int dx = 0, dy = 0;
            if (i < nodePath.size() - 1) {
                Node next = nodePath.get(i + 1);
                dx = next.x - node.x;
                dy = next.y - node.y;
            } else if (i > 0) {
                Node prev = nodePath.get(i - 1);
                dx = node.x - prev.x;
                dy = node.y - prev.y;
            }

            // Sáveltolás a haladási irány alapján (jobb oldali közlekedés)
            float offsetX = 0, offsetY = 0;
            if (dx == 1)       { offsetY = -LANE_OFFSET; } // kelet felé → alsó sáv
            else if (dx == -1) { offsetY =  LANE_OFFSET; } // nyugat felé → felső sáv
            else if (dy == 1)  { offsetX =  LANE_OFFSET; } // észak felé → jobb sáv
            else if (dy == -1) { offsetX = -LANE_OFFSET; } // dél felé → bal sáv

            float centerX = node.x * TILE_SIZE + TILE_SIZE / 2f + offsetX;
            float centerY = node.y * TILE_SIZE + TILE_SIZE / 2f + offsetY;
            route.add(new Vector2(centerX, centerY));
        }

        return route;
    }

    public ArrayList<Vector2> buildPathBetweenCoords(int fromCol, int fromRow, int toCol, int toRow) {
        ArrayList<Vector2> route = new ArrayList<>();
        if (fromCol == toCol && fromRow == toRow) return route;

        // Ha az induló pozíció kívül esik a térképen, visszatérünk
        if (fromCol < 0 || fromCol >= COLS || fromRow < 0 || fromRow >= ROWS) return route;

        boolean[][] visited = new boolean[ROWS][COLS];
        Queue<Node> queue = new LinkedList<>();
        visited[fromRow][fromCol] = true;
        queue.add(new Node(fromCol, fromRow, null));

        Node found = null;
        int[][] deltas = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

        while (!queue.isEmpty()) {
            Node node = queue.poll();
            if (node.x == toCol && node.y == toRow) {
                found = node;
                break;
            }
            for (int[] delta : deltas) {
                int nx = node.x + delta[0];
                int ny = node.y + delta[1];
                if (nx < 0 || ny < 0 || nx >= COLS || ny >= ROWS) continue;
                if (visited[ny][nx]) continue;

                Tile tile = tiles[ny][nx];
                boolean isCurrent = (node.x == fromCol && node.y == fromRow);
                boolean isDestination = (nx == toCol && ny == toRow);

                // Az induló tile szomszédait és a célpontot mindig engedjük
                // Közbenső tile-oknál csak Road és Bridge mehet
                if (isDestination || isCurrent || tile instanceof Road || tile instanceof Bridge) {
                    visited[ny][nx] = true;
                    queue.add(new Node(nx, ny, node));
                }
            }
        }

        if (found == null) return route;

        LinkedList<Node> nodePath = new LinkedList<>();
        Node current = found;
        while (current != null) {
            nodePath.addFirst(current);
            current = current.parent;
        }

        // Sávos waypoint-ok
        for (int i = 0; i < nodePath.size(); i++) {
            Node node = nodePath.get(i);
            int dx = 0, dy = 0;
            if (i < nodePath.size() - 1) {
                Node next = nodePath.get(i + 1);
                dx = next.x - node.x;
                dy = next.y - node.y;
            } else if (i > 0) {
                Node prev = nodePath.get(i - 1);
                dx = node.x - prev.x;
                dy = node.y - prev.y;
            }

            float offsetX = 0, offsetY = 0;
            if (dx == 1)       { offsetY = -LANE_OFFSET; } // kelet felé → alsó sáv
            else if (dx == -1) { offsetY =  LANE_OFFSET; } // nyugat felé → felső sáv
            else if (dy == 1)  { offsetX =  LANE_OFFSET; } // észak felé → jobb sáv
            else if (dy == -1) { offsetX = -LANE_OFFSET; } // dél felé → bal sáv

            float centerX = node.x * TILE_SIZE + TILE_SIZE / 2f + offsetX;
            float centerY = node.y * TILE_SIZE + TILE_SIZE / 2f + offsetY;
            route.add(new Vector2(centerX, centerY));
        }

        return route;
    }

    public ArrayList<Vector2> buildRandomPath(int fromCol, int fromRow) {
        ArrayList<int[]> roadTiles = new ArrayList<>();
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                if (tiles[row][col] instanceof Road || tiles[row][col] instanceof Bridge) {
                    roadTiles.add(new int[]{col, row});
                }
            }
        }
        if (roadTiles.isEmpty()) return new ArrayList<>();

        for (int attempt = 0; attempt < 10; attempt++) {
            int[] target = roadTiles.get(rnd.nextInt(roadTiles.size()));
            if (target[0] == fromCol && target[1] == fromRow) continue;
            ArrayList<Vector2> path = buildPathBetweenCoords(fromCol, fromRow, target[0], target[1]);
            if (!path.isEmpty()) return path;
        }
        return new ArrayList<>();
    }

    public ArrayList<Car> getNpcCars() {
        return npcCars;
    }

    public ArrayList<Tile> getStops() {
        ArrayList<Tile> stops = new ArrayList<>();
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                if (tiles[row][col] instanceof Stop) {
                    stops.add(tiles[row][col]);
                }
            }
        }
        return stops;
    }

    public ArrayList<Vector2> buildRouteThroughStops(Tile... stops) {
        ArrayList<Vector2> route = new ArrayList<>();
        if (stops == null || stops.length < 2) return route;

        for (int i = 0; i < stops.length - 1; i++) {
            ArrayList<Vector2> segment = buildPathBetween(stops[i], stops[i + 1]);
            if (segment.isEmpty()) return new ArrayList<>();
            if (!route.isEmpty() && !segment.isEmpty()) {
                segment.remove(0);
            }
            route.addAll(segment);
        }
        return route;
    }

    public void refreshAllRoads() {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                Tile tile = tiles[row][col];
                if (tile instanceof Road) {
                    updateRoadConnections(col, row); 
                }
            }
        }
    }

    public void updateRoadConnections(int col, int row) {
        // Biztonsági ellenőrzés, hogy ne menjünk ki a pályáról
        if (col < 0 || col >= COLS || row < 0 || row >= ROWS) return;
        
        Tile tile = tiles[row][col];
        if (!(tile instanceof Road)) return;

        Road road = (Road) tile;
        
        // Szomszédok ellenőrzése
        boolean n = (row + 1 < ROWS && tiles[row + 1][col] instanceof RoadType);
        boolean s = (row - 1 >= 0 && tiles[row - 1][col] instanceof RoadType);
        boolean e = (col + 1 < COLS && tiles[row][col + 1] instanceof RoadType);
        boolean w = (col - 1 >= 0 && tiles[row][col - 1] instanceof RoadType);

        RoadVariant variant = RoadVariant.STRAIGHT;
        Direction dir = Direction.NORTH;

        int connections = (n ? 1 : 0) + (s ? 1 : 0) + (e ? 1 : 0) + (w ? 1 : 0);

        if (connections == 4) {
            variant = RoadVariant.CROSS;
            dir = Direction.NORTH;
        } else if (connections == 3) {
            variant = RoadVariant.T_JUNCTION;
            if (!s) dir = Direction.NORTH;
            else if (!w) dir = Direction.EAST;
            else if (!n) dir = Direction.SOUTH;
            else if (!e) dir = Direction.WEST;
        } else if (connections == 2) {
            if (n && s) {
                variant = RoadVariant.STRAIGHT;
                dir = Direction.NORTH;
            } else if (e && w) {
                variant = RoadVariant.STRAIGHT;
                dir = Direction.EAST;
            } else {
                variant = RoadVariant.TURN;
                // Kanyarok irányának beállítása a szomszédok alapján
                if (n && e) dir = Direction.NORTH;
                else if (e && s) dir = Direction.EAST;
                else if (s && w) dir = Direction.SOUTH;
                else if (w && n) dir = Direction.WEST;
            }
        } else {
            variant = RoadVariant.STRAIGHT;
            if (e || w) dir = Direction.EAST;
            else dir = Direction.NORTH;
        }

        // Frissítjük az utat a megfelelő változattal és iránnyal
        road.updateVariant(variant, dir);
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
        Texture cityTex = new Texture("city.png");
        Texture roadTex = new Texture("road.png");

        // 1. Alapozás: Minden fű
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                tiles[row][col] = new Grass(col, row, true, Direction.NORTH, grassTex);
            }
        }


        for (int i = 0; i < ROWS; i++){
            tiles[i][27] = new Road(27, i, true, Direction.EAST, roadTex);
        }

        // 2. FŐÚTVONALAK LÉTREHOZÁSA (Előbb az út kell, hogy mellé építsünk)
        // Vízszintes főút (M0-ás tengely a 15. sorban)
        for (int c = 0; c < COLS; c++) {
            if (c >= 18 && c <= 21) {
                tiles[15][c] = new BridgeType2(c, 15, true, Direction.NORTH); // Duna-híd
            } else if (c == 31) {
                tiles[15][c] = new BridgeType2(c, 15, true, Direction.NORTH);
            } else {
                tiles[15][c] = new Road(c, 15, true, Direction.EAST, roadTex);
            }
        }

        // Függőleges főút (M5/M6 tengely a 15. oszlopban)
        for (int r = 0; r < ROWS; r++) {
            if (r != 15) { // Ne írjuk felül a kereszteződést
                tiles[r][15] = new Road(15, r, true, Direction.NORTH, roadTex);
            }
        }

        // 3. IPARI ZÓNÁK ÚT MELLÉ HELYEZÉSE
        // Északi ipar: a függőleges út (15-ös oszlop) mellé a 14. és 16. oszlopba
        tiles[5][14] = new Mine(14, 5, true, Direction.EAST, mineTex);
        tiles[6][14] = new Mine(14, 6, true, Direction.EAST, mineTex);
        tiles[5][16] = new Factory(16, 5, true, Direction.WEST, factoryTex);
        
        // Dunántúli ipar: a vízszintes út (15-ös sor) mellé a 14. és 16. sorba
        tiles[14][8] = new Factory(8, 14, true, Direction.SOUTH, factoryTex);
        tiles[16][10] = new Factory(10, 16, true, Direction.NORTH, factoryTex);

        // 4. MEZŐGAZDASÁG (Farmok az Alföldön, az út mentén)
        // A függőleges út (15. oszlop) keleti oldalára sorakoztatva
        for (int r = 20; r < 35; r += 3) {
            tiles[r][16] = new Farm(16, r, true, Direction.WEST, farmTex);
        }

        // 5. VÍZRAJZ (Duna, Tisza, Balaton - Vigyázva, hogy ne töröljük az utat)
        // DUNA
        for (int r = 0; r < ROWS; r++) {
            int c = (r < 15) ? 18 : 20;
            if (!(tiles[r][c] instanceof Road || tiles[r][c] instanceof Bridge)) {
                tiles[r][c] = new Water(c, r, false, Direction.NORTH);
                tiles[r][c+1] = new Water(c+1, r, false, Direction.NORTH);
            }
        }

        // TISZA
        for (int r = 0; r < ROWS; r++) {
            int c = 32 + (int)(Math.sin(r * 0.3f) * 2); 
            if (!(tiles[r][c] instanceof Road)) {
                tiles[r][c] = new Water(c, r, false, Direction.NORTH);
            }
        }

        // BALATON
        for (int r = 22; r <= 26; r++) {
            for (int c = 6; c <= 13; c++) {
                if (!(tiles[r][c] instanceof Road)) {
                    tiles[r][c] = new Water(c, r, false, Direction.NORTH);
                }
            }
        }

        // 6. ERDŐK (Dekoráció a szabad helyekre)
        for (int i = 0; i < 15; i++) {
            int bakony_Y = 5 + rnd.nextInt(5);
            int bakony_X = 25 + rnd.nextInt(5);
            if (tiles[bakony_Y][bakony_X] instanceof Grass) {
                tiles[bakony_Y][bakony_X] = new Forest(bakony_X, bakony_Y, true, 5, Direction.NORTH);
            }
        }

        // 7. GARÁZSOK ÉS MEGÁLLÓK (Az út mellett)
        tiles[16][12] = new Garage(12, 16, false, Direction.EAST); 
        tiles[16][26] = new Garage(26, 16, false, Direction.WEST); 
        
        // 1 város a térképen
        tiles[14][13] = new City(13, 14, true, Direction.NORTH, cityTex);

        // 5 megálló az út mellett
        tiles[14][8] = new Stop(8, 14, true, Direction.NORTH);     // vízszintes út felett, 8-as X
        tiles[17][14] = new Stop(14, 17, true, Direction.NORTH);   // függőleges út alatt, 15-ös Y
        tiles[14][25] = new Stop(25, 14, true, Direction.NORTH);   // vízszintes út felett, 25-ös X
        tiles[14][32] = new Stop(32, 14, true, Direction.NORTH);   // vízszintes út felett, 32-es X
        tiles[16][35] = new Stop(35, 16, true, Direction.NORTH);   // függőleges út alatt, 35-ös X
        

                //if !True
        for (int i = 0; i < COLS; i++){
            if ((i >= 20 && i <= 21 )|| i == 33) {
                tiles[28][i] = new BridgeType2(i, 28, true, Direction.NORTH); // Duna-híd
            } else {
                tiles[28][i] = new Road(i, 28, true, Direction.EAST, roadTex);
            }
        }
   
   
    }

    private void spawnNpcCars() {
        ArrayList<int[]> roadTiles = new ArrayList<>();
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                if (tiles[row][col] instanceof Road) {
                    roadTiles.add(new int[]{col, row});
                }
            }
        }
        if (roadTiles.isEmpty()) return;

        for (int i = 0; i < NPC_CAR_COUNT; i++) {
            int[] startTile = roadTiles.get(rnd.nextInt(roadTiles.size()));
            ArrayList<Vector2> initialPath = buildRandomPath(startTile[0], startTile[1]);
            if (initialPath.isEmpty()) continue;
            npcCars.add(new Car(initialPath, this));
        }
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

    private ArrayList<City> listCityTiles() {
        ArrayList<City> cityTiles = new ArrayList<>();
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                if (tiles[row][col] instanceof City) {
                    cityTiles.add((City) tiles[row][col]);
                }
            }
        }
        return cityTiles;
    }

    private ArrayList<Tile> listAvailableCityTiles(City city) {
        ArrayList<Tile> available = new ArrayList<>();
        int[][] neighbours = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        for (int[] delta : neighbours) {
            int actCol = city.x + delta[0];
            int actRow = city.y + delta[1];
            if (actCol >= 0 && actCol < COLS && actRow >= 0 && actRow < ROWS) {
                if (tiles[actRow][actCol] instanceof Grass) available.add(tiles[actRow][actCol]);
            }
        }
        return available;
    }

    private void CitySpread() {
        ArrayList<City> cityTiles = listCityTiles();
        if (cityTiles.isEmpty()) return;
        java.util.Collections.shuffle(cityTiles);

        for (City city : cityTiles) {
            if (!city.hasReceivedDelivery()) continue;
            if (!hasRoadNeighbour(city.getX(), city.getY())) continue;

            ArrayList<Tile> availableTiles = listAvailableCityTiles(city);
            if (!availableTiles.isEmpty()) {
                int rndNum = rnd.nextInt(availableTiles.size());
                Tile chosen = availableTiles.get(rndNum);
                tiles[chosen.getY()][chosen.getX()] = new City(chosen.getX(), chosen.getY(), true, Direction.NORTH, new Texture("city.png"));
                break;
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

    public int getSpeedLimitAt(float worldX, float worldY) {
        int col = (int)(worldX / TILE_SIZE);
        int row = (int)(worldY / TILE_SIZE);

        if (col < 0 || col >= COLS || row < 0 || row >= ROWS) return -1;

        Tile tile = tiles[row][col];
        if (tile instanceof Bridge) {
            return ((Bridge) tile).getSpeedLimit();
        }
        return -1;
    }

    private void updateAllRoadVariants() {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                updateRoadVariant(col, row);
            }
        }
    }

    /**
     * Visszaadja, hogy egy adott pozíción kereszteződés van-e (CROSS vagy T_JUNCTION),
     * és hogy a belépési irány alapján meg kell-e állni.
     * dx, dy: a jármű haladási iránya tile-egységekben (-1, 0, vagy 1)
     */
    public boolean isIntersectionStop(float worldX, float worldY, int dx, int dy) {
        int col = (int)(worldX / TILE_SIZE);
        int row = (int)(worldY / TILE_SIZE);
        if (col < 0 || col >= COLS || row < 0 || row >= ROWS) return false;

        Tile tile = tiles[row][col];
        if (!(tile instanceof Road)) return false;

        Road road = (Road) tile;
        RoadVariant variant = road.getVariant();

        if (variant == RoadVariant.CROSS) {
            return true;
        }

        if (variant == RoadVariant.T_JUNCTION) {
        Direction missingDir = road.getDirection();
        Direction comingFrom = directionFromDelta(dx, dy);
        // A szárból érkezők iránya megegyezik a hiányzó ág irányával
        return comingFrom == missingDir;
    }

        return false;
    }

    private Direction directionFromDelta(int dx, int dy) {
        if (dx == 1)  return Direction.EAST;
        if (dx == -1) return Direction.WEST;
        if (dy == 1)  return Direction.NORTH;
        if (dy == -1) return Direction.SOUTH;
        return Direction.NORTH;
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

        for (Car car : npcCars) {
            car.dispose();
        }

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