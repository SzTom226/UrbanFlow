package io.github.some_example_name;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.JsonWriter;
import io.github.some_example_name.VehicleType.Vehicle;
import io.github.some_example_name.VehicleType.Bus;
import io.github.some_example_name.VehicleType.Car;
import io.github.some_example_name.VehicleType.Truck;
import java.util.*;

public class Game2 {
    private Map map;
    private Player player;
    private SpriteBatch batch;
    private ShapeRenderer shapeRenderer;
    private GameState gameState;
    private Hud hud;
    private Minimap minimap;
    private PlacementManager placementManager;
    private boolean mainMenuRequested;
    private GarageScreen garageScreen;
    private MineScreen mineScreen;
    private StopScreen stopScreen;
    private CityScreen cityScreen;
    private FactoryScreen factoryScreen;

    private OrthographicCamera camera;

    private String currentSaveFileName; // Aktuális mentési fájl

    private static final float ZOOM_STEP = 0.1f;
    private static final float ABSOLUTE_MIN_ZOOM = 0.4f;
    public static final float HUD_HEIGHT = 175f;

    private int lastDragX;
    private int lastDragY;
    private int mapViewportHeight;

    public Game2(SpriteBatch batch, ShapeRenderer shapeRenderer, String playerName, int initialMoney, String saveFileName) {
        QueueManager.waitingVehicles.clear();
        
        this.batch = batch;
        this.shapeRenderer = shapeRenderer;
        this.currentSaveFileName = saveFileName; // Fájlnév rögzítése
        mapViewportHeight = (int)(Gdx.graphics.getWidth() - HUD_HEIGHT);
        
        camera = new OrthographicCamera(Gdx.graphics.getWidth(), mapViewportHeight);
        
        map = new Map(); 
        player = new Player(0, 0, playerName, this, initialMoney);
        gameState = GameState.RUNNING;
        placementManager = new PlacementManager(map, player, camera);
        minimap = new Minimap();
        
        float initialVisibleTiles = 15f; 
        camera.zoom = (initialVisibleTiles * Map.TILE_SIZE) / Gdx.graphics.getWidth();
        camera.position.set(10 * Map.TILE_SIZE, 10 * Map.TILE_SIZE, 0);
        
        applyZoomConstraints();
        map.clampCamera(camera);
        camera.update();

        // Game2.java - Javított hívás
        hud = new Hud(
            Gdx.graphics.getWidth(), 
            Gdx.graphics.getHeight(), 
            player, 
            this::requestMainMenu, 
            this::pauseGame, 
            this::resumeGame, 
            placementManager::undo,
            placementManager::redo,
            () -> placementManager.setMode(PlacementMode.ROAD), // 9. hely: Ez lesz az onPencilClick
            this::saveGame                                     // 10. hely: Ez lesz az onSaveRequested
        );


        // Game2.java részlet
        this.garageScreen = new GarageScreen(hud.getSkin(), this.player, () -> {
            this.resumeGame(); // Ha bezárjuk a garázst, folytatódik a játék
            setupInput();      // És visszaadjuk az irányítást a térképnek
        });

        setupInput(); // Bemenet visszaadása a térképnek
    }

    private void applyZoomConstraints() {
        float mapWidth = Map.COLS * Map.TILE_SIZE;
        float mapHeight = Map.ROWS * Map.TILE_SIZE;
        
        float maxZoomX = mapWidth / Gdx.graphics.getWidth();
        float maxZoomY = mapHeight / mapViewportHeight;
        float maxAllowedZoom = Math.min(maxZoomX, maxZoomY);

        camera.zoom = MathUtils.clamp(camera.zoom, ABSOLUTE_MIN_ZOOM, maxAllowedZoom);
    }

    private void setupInput() {
        InputMultiplexer inputMux = new InputMultiplexer();
        inputMux.addProcessor(hud.getStage());
        inputMux.addProcessor(new InputAdapter() {
            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                if (gameState == GameState.PAUSED && hud.getActiveModel() != Hud.ActiveModel.PAUSE_CLICKED) return false;
                
                System.out.println("Kattintas tortent: " + screenX + ", " + screenY);

                if (minimap.isClicked(screenX, screenY)) {
                    Vector2 target = minimap.getMapPositionFromClick(screenX, screenY);
                    camera.position.set(target.x, target.y, 0);
                    map.clampCamera(camera);
                    return true;
                }

                Vector3 worldCoords = camera.unproject(new Vector3(screenX, screenY, 0), 0, (int) HUD_HEIGHT, Gdx.graphics.getWidth(), mapViewportHeight);
                int row = (int) (worldCoords.x / Map.TILE_SIZE);
                int col = (int) (worldCoords.y / Map.TILE_SIZE);

                System.out.println("Kattintas tortent: " + col + ", " + row);

                if (map.getTile(col, row) instanceof Garage) {
                    if (gameState == GameState.PAUSED) return false; // Garage ne nyíljon meg pause alatt
                    pauseGame();
                    System.out.println("GARAGE PRESSED");
                    garageScreen.show();
                    return true;
                }

                if (map.getTile(col, row) instanceof Stop) {
                    if (gameState == GameState.PAUSED) return false;
                    Stop clickedStop = (Stop) map.getTile(col, row);
                    pauseGame();
                    System.out.println("STOP PRESSED");
                    stopScreen = new StopScreen(hud.getSkin(), player, clickedStop, map, () -> {
                        resumeGame();
                        setupInput();
                    });
                    stopScreen.show();
                    return true;
                }

                if (map.getTile(col, row) instanceof Factory) {
                    if (gameState == GameState.PAUSED) return false;
                    Factory clickedFactory = (Factory) map.getTile(col, row);
                    pauseGame();
                    System.out.println("FACTORY PRESSED");
                    factoryScreen = new FactoryScreen(hud.getSkin(), player, clickedFactory, map, () -> {
                        resumeGame();
                        setupInput();
                    });
                    factoryScreen.show();
                    return true;
                }

                if (map.getTile(col, row) instanceof City) {
                    if (gameState == GameState.PAUSED) return false;
                    City clickedCity = (City) map.getTile(col, row);
                    pauseGame();
                    System.out.println("CITY PRESSED");
                    cityScreen = new CityScreen(hud.getSkin(), player, clickedCity, map, () -> {
                        resumeGame();
                        setupInput();
                    });
                    cityScreen.show();
                    return true;
                }

                if (map.getTile(col, row) instanceof Farm) {
                    if (gameState == GameState.PAUSED) return false;
                    Farm clickedFarm = (Farm) map.getTile(col, row);
                    pauseGame();
                    System.out.println("FARM PRESSED");
                    mineScreen = new MineScreen(hud.getSkin(), player, clickedFarm.getAvailableOffers(), map, () -> {
                        resumeGame();
                        setupInput();
                    }, "Farm - Szállítási ajánlatok");
                    mineScreen.show();
                    return true;
                }

                if (map.getTile(col, row) instanceof Mine) {
                    if (gameState == GameState.PAUSED) return false; // Mine ne nyíljon meg pause alatt
                    Mine clickedMine = (Mine) map.getTile(col,row);
                    pauseGame();
                    System.out.println("MINE PRESSED");
                    mineScreen = new MineScreen(hud.getSkin(), player, clickedMine.getAvailableOffers(), map, () -> {
                            resumeGame();
                            setupInput();
                        }, "Bánya - Szállítási ajánlatok");
                    mineScreen.show();
                    return true;
                }

                lastDragX = screenX;
                lastDragY = screenY;
                return true;
            }

            @Override
            public boolean touchDragged(int screenX, int screenY, int pointer) {
                if (gameState == GameState.PAUSED && hud.getActiveModel() != Hud.ActiveModel.PAUSE_CLICKED) return false;

                if (minimap.isClicked(screenX, screenY)) {
                    Vector2 target = minimap.getMapPositionFromClick(screenX, screenY);
                    camera.position.set(target.x, target.y, 0);
                    map.clampCamera(camera);
                    return true;
                }

                if (placementManager.getMode() == PlacementMode.NONE) {
                    float deltaX = (lastDragX - screenX) * camera.zoom;
                    float deltaY = (screenY - lastDragY) * camera.zoom;
                    camera.translate(deltaX, deltaY);
                    
                    lastDragX = screenX;
                    lastDragY = screenY;
                    return true;
                }
                return false;
            }

            @Override
            public boolean scrolled(float amountX, float amountY) {
                if (gameState == GameState.PAUSED && hud.getActiveModel() != Hud.ActiveModel.PAUSE_CLICKED) return false;

                camera.zoom += amountY * ZOOM_STEP;
                applyZoomConstraints();
                return true;
            }
        });
        Gdx.input.setInputProcessor(inputMux);
    }

    public void render() {
        // 1. TÉRKÉP VIEWPORT – csak a HUD feletti területre
        Gdx.gl.glViewport(0, (int)HUD_HEIGHT, Gdx.graphics.getWidth(), mapViewportHeight);

        map.render(batch, shapeRenderer, camera, Map.TILE_SIZE);

        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        if (gameState == GameState.RUNNING || hud.getActiveModel() == Hud.ActiveModel.PAUSE_CLICKED) {
            placementManager.renderGhost(batch, 0, 0, Map.TILE_SIZE);
        }
        batch.end();

        // Járművek
        batch.begin();
        for (Vehicle v : player.getMyVehicles()) {
            v.render(batch, 0, 0, 1f);
        }

        for (Car car : map.getNpcCars()) {
            car.render(batch, 0, 0, 1f);
        }

        batch.end();

        // 2. TELJES KÉPERNYŐ VIEWPORT – minimap és HUD
        Gdx.gl.glViewport(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());

        minimap.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        minimap.render(map, batch, shapeRenderer, camera, player.getMyVehicles());

        hud.getStage().getViewport().apply();
        hud.draw();

        if (garageScreen != null && garageScreen.isVisible()) {
            garageScreen.update();
            garageScreen.render();
        }
        if (mineScreen != null && mineScreen.isVisible()) {
            mineScreen.update();
            mineScreen.render();
        }
        if (cityScreen != null && cityScreen.isVisible()) {
            cityScreen.update();
            cityScreen.render();
        }
        if (factoryScreen != null && factoryScreen.isVisible()) {
            factoryScreen.update();
            factoryScreen.render();
        }
        if (stopScreen != null && stopScreen.isVisible()) {
            stopScreen.update();
            stopScreen.render();
        }
    }
    
    public void act(float delta) {
        if (delta > 0.1f) {
            delta = 0.1f;
        }
        
        if (gameState != GameState.GAME_OVER && player.getMoney() < 0) {
            gameState = GameState.GAME_OVER;
            map.StopMap();
            hud.showGameOver();
            return;
        }

       if (gameState == GameState.RUNNING) {
            float gameSpeed = hud.getGameSpeed();
            map.update(delta * gameSpeed);

            // Snapshot lista frissítése
            io.github.some_example_name.VehicleType.Vehicle.allVehicleSnapshots.clear();
            for (Vehicle v : player.getMyVehicles()) {
                io.github.some_example_name.VehicleType.Vehicle.allVehicleSnapshots.add(
                    new OvertakeHelper.VehicleSnapshot(v.getPosition(), v.getSpeed())
                );
            }
            for (io.github.some_example_name.VehicleType.Car car : map.getNpcCars()) {
                io.github.some_example_name.VehicleType.Vehicle.allVehicleSnapshots.add(
                    new OvertakeHelper.VehicleSnapshot(car.getPosition(), car.getSpeed())
                );
            }

            for (Vehicle v : player.getMyVehicles()) {
                v.update(delta * gameSpeed);
            }
        }

        // Minden járműnek beállítjuk a map-et
        for (Vehicle v : player.getMyVehicles()) {
            v.setMap(map);
        }

        boolean escConsumed = false;

        // 1. Screenek ESC kezelése (ezek a legmagasabb prioritásúak)
        if (garageScreen != null && garageScreen.isVisible()) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
                garageScreen.hide();
                escConsumed = true;
            }
        }
        if (mineScreen != null && mineScreen.isVisible()) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
                mineScreen.hide();
                escConsumed = true;
            }
        }
        if (cityScreen != null && cityScreen.isVisible()) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
                cityScreen.hide();
                escConsumed = true;
            }
        }
        if (factoryScreen != null && factoryScreen.isVisible()) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
                factoryScreen.hide();
                escConsumed = true;
            }
        }
        if (stopScreen != null && stopScreen.isVisible()) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
                stopScreen.hide();
                escConsumed = true;
            }
        }

        // 2. Placement mód ESC kezelése
        if (!escConsumed && placementManager.getMode() != PlacementMode.NONE) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
                placementManager.setMode(PlacementMode.NONE);
                escConsumed = true;
            }
        }

        // 3. PlacementManager input (ESC nélkül, azt már kezeltük)
        if (gameState == GameState.RUNNING || hud.getActiveModel() == Hud.ActiveModel.PAUSE_CLICKED) {
            placementManager.handleInput(0, 0, Map.TILE_SIZE);
        }

        if (gameState == GameState.RUNNING) {
            float gameSpeed = hud.getGameSpeed();
            map.update(delta * gameSpeed);
            for (Vehicle v : player.getMyVehicles()) {
                v.update(delta * gameSpeed);
            }
        }

        // 4. HUD act – escConsumed-et átadjuk, hogy ne nyissa meg a pause menüt
        hud.setEscConsumed(escConsumed);
        hud.act(delta);
    }

    public void dispose() {
        map.dispose();
        placementManager.dispose();
        hud.dispose();
        QueueManager.waitingVehicles.clear();
    }

    

    private void requestMainMenu() { mainMenuRequested = true; }
    public boolean consumeMainMenuRequest() { if (mainMenuRequested) { mainMenuRequested = false; return true; } return false; }
    
    private void pauseGame() { 
        gameState = GameState.PAUSED; 
        this.map.StopMap();
    }
    private void resumeGame() {
        gameState = GameState.RUNNING;
        this.map.resumeMap();
    }

    public void resize(int width, int height) {
        mapViewportHeight = (int)(height - HUD_HEIGHT);
        camera.viewportWidth = width;
        camera.viewportHeight = mapViewportHeight;
        camera.update();

        hud.getStage().getViewport().update(width, height, true);

        if (garageScreen != null) garageScreen.resize(width, height);
        if (cityScreen != null) cityScreen.resize(width, height);
        if (factoryScreen != null) factoryScreen.resize(width, height);
        if (mineScreen != null) mineScreen.resize(width, height);
        if (stopScreen != null) stopScreen.resize(width, height);
    }

    public void saveGame() {
        System.out.println("Mentes folyamatban: " + currentSaveFileName);
    
        GameStateSave save = new GameStateSave();
        
        // 1. Pénz és Dátum mentése a HUD-ból
        save.playerName = player.name;
        save.money = player.getMoney();
        save.currentYear = hud.getGameYear();
        save.currentMonth = hud.getGameMonth();
        save.currentDay = hud.getGameDay();

        // 2. Mezők mentése
        for (Tile[] row : this.map.getAllTiles()) {
            for (Tile t : row) {
                if (!"Grass".equals(t.getTypeName())) {
                    GameStateSave.TileSave ts = new GameStateSave.TileSave();
                    ts.x = t.getX();
                    ts.y = t.getY();
                    ts.type = t.getTypeName();
                    ts.direction = t.getDirection().name(); // Az irány elmentése stringként (pl. "NORTH", "EAST")
                    
                    if (t instanceof Forest) {
                        ts.treeCount = ((Forest) t).getNumberOfTrees();
                    }
                    save.tiles.add(ts);
                }
            }
        }

        for (io.github.some_example_name.VehicleType.Vehicle v : player.getMyVehicles()) {
            GameStateSave.VehicleSave vs = new GameStateSave.VehicleSave();
            vs.type = v.getCategory().name();
            vs.x = v.getPosition().x;
            vs.y = v.getPosition().y;
            vs.fulfillment = (int)v.getFulfillment();
            
            // --- ÚTVONALAK KIMENTÉSE ---
            if (v.getPath() != null) {
                for (Vector2 p : v.getPath()) {
                    vs.path.add(new GameStateSave.PointSave(p.x, p.y));
                }
            }
            if (v.getDeliveryPath() != null) {
                for (Vector2 p : v.getDeliveryPath()) {
                    vs.deliveryPath.add(new GameStateSave.PointSave(p.x, p.y));
                }
            }
            vs.currentTargetIndex = v.getCurrentTargetIndex();
            
            save.vehicles.add(vs);
        }

        // 3. Írás JSON fájlba
        try {
            Json json = new Json();
            json.setOutputType(JsonWriter.OutputType.json);
            String jsonText = json.prettyPrint(save);
            
            // ÚJ: Mappa létrehozása az assets-en belül, ha még nem létezik
            FileHandle saveFolder = Gdx.files.local("saves");
            if (!saveFolder.exists()) {
                saveFolder.mkdirs();
            }
            
            // Fájl mentése a saves mappába
            FileHandle file = Gdx.files.local("saves/" + currentSaveFileName);
            file.writeString(jsonText, false);
            
            System.out.println("Sikeres mentes: " + file.path());
        } catch (Exception e) {
            System.err.println("Hiba a mentes soran: " + e.getMessage());
        }
    }

    public void loadFromSave(GameStateSave save) {
        QueueManager.waitingVehicles.clear();
        io.github.some_example_name.VehicleType.Vehicle.allVehicleSnapshots.clear();
        
        // 1. Pénz visszaállítása
        // A wallet.spendMoney és addIncome metódusokat használjuk az aktuális egyenleg módosításához
        this.player.getWallet().addIncome(save.money - this.player.getMoney());

        // 2. Dátum visszaállítása a HUD-on
        if (save.currentYear > 0 && save.currentMonth > 0 && save.currentDay > 0) {
            this.hud.setGameDate(save.currentYear, save.currentMonth, save.currentDay);
        } else {
            this.hud.setGameDate(2026, 4, 1); // Alapértelmezett kezdődátum régi mentés esetén
        }

        // 3. Térkép alaphelyzetbe állítása (Minden mező legyen fű, mielőtt rátöltjük a mentést)
        // Ez biztosítja, hogy a régi épületek ne maradjanak ott
        Texture grassTexture = new Texture("grass.png");
        Texture factoryTex = new Texture("factory.png");
        Texture farmTex = new Texture("farm.png");
        Texture mineTex = new Texture("mine.png");
        Texture cityTex = new Texture("city.png");

        for (int row = 0; row < Map.ROWS; row++) {
            for (int col = 0; col < Map.COLS; col++) {
                this.map.placeTile(col, row, new Grass(col, row, true, Direction.NORTH, grassTexture));
            }
        }

        // 4. Mentett mezők betöltése
        for (GameStateSave.TileSave ts : save.tiles) {
            Tile newTile = null;
            
            // A mentett string visszaalakítása Direction enummá
            // Ha a mentés régi és nincs benne irány, alapértelmezettként NORTH-ot használunk
            Direction dir = Direction.NORTH; 
            if (ts.direction != null) {
                try {
                    dir = Direction.valueOf(ts.direction);
                } catch (IllegalArgumentException e) {
                    dir = Direction.NORTH;
                }
            }

            // A típusnevek (getTypeName()) alapján hozzuk létre az objektumokat
            if ("Road".equals(ts.type)) {
                Texture roadTex = new Texture("road.png");
                newTile = new Road(ts.x, ts.y, true, dir, roadTex);
            } 
            else if ("Stop".equals(ts.type)) {
                newTile = new Stop(ts.x, ts.y, true, dir);
            } 
            else if ("Garage".equals(ts.type)) {
                newTile = new Garage(ts.x, ts.y, true, dir);
            } 
            else if ("Bridge1".equals(ts.type)) {
                newTile = new BridgeType1(ts.x, ts.y, true, dir);
            } 
            else if ("Bridge2".equals(ts.type)) {
                newTile = new BridgeType2(ts.x, ts.y, true, dir);
            } 
            else if ("Bridge3".equals(ts.type)) {
                newTile = new BridgeType3(ts.x, ts.y, true, dir);
            } 
            else if ("Forest".equals(ts.type)) {
                // Az erdőnél a mentett fák számát is átadjuk
                newTile = new Forest(ts.x, ts.y, true, ts.treeCount, dir);
            } 
            else if ("Water".equals(ts.type)) {
                newTile = new Water(ts.x, ts.y, false, dir);
            }
            else if ("Factory".equals(ts.type)) {
                newTile = new Factory(ts.x, ts.y, true, dir, factoryTex);
            }
            else if ("Farm".equals(ts.type)) {
                newTile = new Farm(ts.x, ts.y, true, dir, farmTex);
            }
            else if ("Mine".equals(ts.type)) {
                newTile = new Mine(ts.x, ts.y, true, dir, mineTex);
            }
            else if ("City".equals(ts.type)) {
                newTile = new City(ts.x, ts.y, true, dir, cityTex);
            }

            // Ha sikerült beazonosítani a típust, lehelyezzük a térképre
            if (newTile != null) {
                this.map.placeTile(ts.x, ts.y, newTile);
            }
        }

        this.player.getMyVehicles().clear(); 
        for (GameStateSave.VehicleSave vs : save.vehicles) {
            ArrayList<Vector2> tempPath = new ArrayList<>();
            tempPath.add(new Vector2(vs.x, vs.y));
            
            Vehicle v = null;
            if ("BUS".equals(vs.type)) {
                v = new Bus(tempPath, player);
            } else if ("TRUCK".equals(vs.type)) {
                v = new Truck(tempPath, player);
            }

            if (v != null) {
                v.setMap(map);
                v.setFulfillment(vs.fulfillment);
                
                // --- ÚTVONALAK VISSZAOLVASÁSA ---
                ArrayList<Vector2> restoredPath = new ArrayList<>();
                for (GameStateSave.PointSave p : vs.path) {
                    restoredPath.add(new Vector2(p.x, p.y));
                }
                
                ArrayList<Vector2> restoredDeliveryPath = new ArrayList<>();
                for (GameStateSave.PointSave p : vs.deliveryPath) {
                    restoredDeliveryPath.add(new Vector2(p.x, p.y));
                }
                
                if (!restoredPath.isEmpty()) {
                    v.restoreRouteState(
                        restoredPath, 
                        restoredDeliveryPath.isEmpty() ? null : restoredDeliveryPath, 
                        vs.currentTargetIndex
                    );

                    if (v instanceof Bus) {
                        io.github.some_example_name.Offer.RouteOffer dummyRoute = new io.github.some_example_name.Offer.RouteOffer(
                            "Visszatöltött Járat",
                            restoredDeliveryPath.isEmpty() ? restoredPath : restoredDeliveryPath,
                            new ArrayList<>(),
                            300,
                            3
                        );
                        ((Bus) v).restoreAssignedRoute(dummyRoute);
                    } else if (v instanceof Truck) {
                        io.github.some_example_name.Offer.CargoType dummyCargo = new io.github.some_example_name.Offer.Produce(10, 1500);
                        io.github.some_example_name.Offer.Offer dummyOffer = new io.github.some_example_name.Offer.Offer(dummyCargo, null, null, 1);
                        v.restoreAssignedOffer(dummyOffer);
                    }
                }
                
                player.addVehicle(v);
            }
        }
        this.map.refreshAllRoads();

        System.out.println("Jatek sikeresen betoltve!");
    }
}