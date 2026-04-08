package io.github.some_example_name;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;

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

    private OrthographicCamera camera;

    private static final float ZOOM_STEP = 0.1f;
    private static final float ABSOLUTE_MIN_ZOOM = 0.4f; 

    private int lastDragX;
    private int lastDragY;

    public Game2(SpriteBatch batch, ShapeRenderer shapeRenderer, String playerName, int initialMoney) {
        this.batch = batch;
        this.shapeRenderer = shapeRenderer;
        
        camera = new OrthographicCamera(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        
        map = new Map(); 
        player = new Player(0, 0, playerName, this, initialMoney);
        gameState = GameState.RUNNING;
        placementManager = new PlacementManager(map, player);
        minimap = new Minimap();
        
        float initialVisibleTiles = 15f; 
        camera.zoom = (initialVisibleTiles * Map.TILE_SIZE) / Gdx.graphics.getWidth();
        camera.position.set(10 * Map.TILE_SIZE, 10 * Map.TILE_SIZE, 0);
        
        applyZoomConstraints(); 
        map.clampCamera(camera); 
        camera.update();

        hud = new Hud(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), player, 
                      this::requestMainMenu, this::pauseGame, this::resumeGame, 
                      () -> placementManager.setMode(PlacementMode.ROAD));


        this.garageScreen = new GarageScreen(hud.getSkin(), () -> {
            this.resumeGame(); // Ha bezárjuk a garázst, folytatódik a játék
            setupInput();      // És visszaadjuk az irányítást a térképnek
        });

        setupInput(); // Bemenet visszaadása a térképnek
    }

    private void applyZoomConstraints() {
        float mapWidth = Map.COLS * Map.TILE_SIZE;
        float mapHeight = Map.ROWS * Map.TILE_SIZE;
        
        float maxZoomX = mapWidth / Gdx.graphics.getWidth();
        float maxZoomY = mapHeight / Gdx.graphics.getHeight();
        float maxAllowedZoom = Math.min(maxZoomX, maxZoomY);

        camera.zoom = MathUtils.clamp(camera.zoom, ABSOLUTE_MIN_ZOOM, maxAllowedZoom);
    }

    private void setupInput() {
        InputMultiplexer inputMux = new InputMultiplexer();
        inputMux.addProcessor(hud.getStage());
        inputMux.addProcessor(new InputAdapter() {
            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                System.out.println("Kattintas tortent: " + screenX + ", " + screenY);
                if (gameState == GameState.PAUSED) return false;

                if (minimap.isClicked(screenX, screenY)) {
                    Vector2 target = minimap.getMapPositionFromClick(screenX, screenY);
                    camera.position.set(target.x, target.y, 0);
                    map.clampCamera(camera);
                    return true;
                }

                Vector3 worldCoords = camera.unproject(new Vector3(screenX, screenY, 0));
                int row = (int) (worldCoords.x / Map.TILE_SIZE);
                int col = (int) (worldCoords.y / Map.TILE_SIZE);

                System.out.println("Kattintas tortent: " + col + ", " + row);

                if (map.getTile(col, row) instanceof Garage) {
                    pauseGame();
                    garageScreen.show();
                    System.out.println("GARAGE PRESSED");
                    return true;
                }

                lastDragX = screenX;
                lastDragY = screenY;
                return true;
            }

            @Override
            public boolean touchDragged(int screenX, int screenY, int pointer) {
                if (gameState == GameState.PAUSED) return false;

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
                if (gameState == GameState.PAUSED) return false;
                camera.zoom += amountY * ZOOM_STEP;
                applyZoomConstraints();
                return true;
            }
        });
        Gdx.input.setInputProcessor(inputMux);
    }

    public void render() {
        // 1. VILÁG RAJZOLÁSA
        map.render(batch, shapeRenderer, camera, Map.TILE_SIZE);

        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        placementManager.renderGhost(batch, 0, 0, Map.TILE_SIZE);
        batch.end();

        // 2. MINIMAP RAJZOLÁSA
        minimap.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        minimap.render(map, batch, shapeRenderer, camera);

        // 3. HUD RAJZOLÁSA
        hud.getStage().getViewport().apply(); 
        hud.draw();

        // 4. GARÁZS RAJZOLÁSA (Plusz kód)
        // Csak akkor rajzolunk, ha létezik az objektum és láthatóvá tettük
        if (garageScreen != null && garageScreen.isVisible()) {
            // Fontos: a garageScreen saját stage-ét és viewportját használjuk
            garageScreen.update(); // Frissíti a belső logikát (pl. ESC figyelés)
            garageScreen.render(); // Kirajzolja a garázs ablakot a HUD tetejére
        }
    }
    
    public void act(float delta) {
        if (gameState == GameState.RUNNING) {
            placementManager.handleInput(0, 0, Map.TILE_SIZE); 
            hud.act(delta);
        }
    }

    public void dispose() {
        map.dispose();
        placementManager.dispose();
        hud.dispose();
    }

    public void resize(int width, int height) {
        // Frissítjük a kamerát
        camera.viewportWidth = width;
        camera.viewportHeight = height;
        camera.update();

        // Frissítjük a HUD-ot (Stage-et)
        hud.getStage().getViewport().update(width, height, true);

        // Frissítjük a Garázst, ha létezik
        if (garageScreen != null) {
            garageScreen.resize(width, height);
        }
    }

    private void requestMainMenu() { mainMenuRequested = true; }
    public boolean consumeMainMenuRequest() { if (mainMenuRequested) { mainMenuRequested = false; return true; } return false; }
    private void pauseGame() { gameState = GameState.PAUSED; }
    private void resumeGame() { gameState = GameState.RUNNING; }
}