package io.github.some_example_name;

import java.util.ArrayList;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;

import io.github.some_example_name.VehicleType.Bus;

public class Game2 {
    private Map map;
    private Player player;
    private SpriteBatch batch;
    private ShapeRenderer shapeRenderer;
    private GameState gameState;
    private Hud hud;
    private PlacementManager placementManager;
    // Ezt a flaget állítja a HUD, a tényleges képernyőváltást GameScreen végzi.
    private boolean mainMenuRequested;

    // panning offsets
    private int offsetX = 0;
    private int offsetY = 0;
    private int lastDragX;
    private int lastDragY;

    // zoom scale
    private float scale = 2.0f; // start zoomed in
    private static final float MIN_SCALE = 0.5f;
    private static final float MAX_SCALE = 4.0f;
    private static final float SCALE_STEP = 0.1f;

    // forest growth
    private float forestGrowTimer = 0f;
    private float forestSpreadTimer = 0f;
    private Bus npcBus;
    private static final float FOREST_GROW_INTERVAL = 5f;
    private static final float FOREST_SPREAD_INTERVAL = 10F;

    public Game2(SpriteBatch batch, ShapeRenderer shapeRenderer, String playerName, int initialMoney) {
        this.batch = batch;
        this.shapeRenderer = shapeRenderer;
        map = new Map();
        // A játékos neve és pénze az Új Játék ablakból érkezik.
        player = new Player(0, 0, playerName, this, initialMoney);
        gameState = GameState.RUNNING;
        placementManager = new PlacementManager(map);
        
        // HUD létrehozása
        // A HUD főmenü gombja ezt a callbacket hívja, így itt csak kérés születik.
        hud = new Hud(
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight(),
            player,
            this::requestMainMenu,
            this::pauseGame,
            this::resumeGame,
            () -> placementManager.setMode(PlacementMode.ROAD),  // ceruza → út
            () -> placementManager.setMode(PlacementMode.STOP)   // notepad → megálló
        );

        ArrayList<Vector2> customPath = map.getCustomBusPath();

        if (!customPath.isEmpty()) {
            this.npcBus = new Bus(customPath, player);
        }


        // InputMultiplexer: HUD stage + térkép input
        InputMultiplexer inputMux = new InputMultiplexer();
        inputMux.addProcessor(hud.getStage());  // HUD gombok kezelése
        inputMux.addProcessor(new InputAdapter() {
            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                // Szünet alatt a térképmozgatás/zoom inputokat blokkoljuk.
                if (gameState == GameState.PAUSED) return false;
                if (placementManager.getMode() != PlacementMode.NONE) return false;

                lastDragX = screenX;
                lastDragY = screenY;
                return true;
            }

            @Override
            public boolean touchDragged(int screenX, int screenY, int pointer) {
                if (gameState == GameState.PAUSED) {
                    return false;
                }
                if (placementManager.getMode() != PlacementMode.NONE) return false;
                int dx = screenX - lastDragX;
                int dy = screenY - lastDragY;
                offsetX += dx;
                offsetY -= dy;
                lastDragX = screenX;
                lastDragY = screenY;
                return true;
            }

            @Override
            public boolean scrolled(float amountX, float amountY) {
                if (gameState == GameState.PAUSED) {
                    return false;
                }
                // wheel away/up increases scale, towards/ down decreases
                scale -= amountY * SCALE_STEP;
                if (scale < MIN_SCALE) scale = MIN_SCALE;
                if (scale > MAX_SCALE) scale = MAX_SCALE;
                return true;
            }
        });
        Gdx.input.setInputProcessor(inputMux);
    }

    public void render() {
        // compute tile size based on current scale
        float tileSize = Map.TILE_SIZE * scale;
        // map.ForestSpread();
        map.render(batch, shapeRenderer, offsetX, offsetY, tileSize);

        batch.begin();
        placementManager.renderGhost(batch, offsetX, offsetY, tileSize);
        batch.end();
        if (npcBus != null) {
            batch.begin(); // Fontos: a busz textúra, tehát batch kell neki
            npcBus.render(batch, offsetX, offsetY, scale);
            batch.end();
        }
        
        // HUD rajzolása
        hud.draw();
    }
    
    public void act(float delta) {
        if (gameState == GameState.RUNNING) {
            float tileSize = Map.TILE_SIZE * scale;
            placementManager.handleInput(offsetX, offsetY, tileSize);
            // HUD tudja, hogy placement módban vagyunk-e
            hud.setPlacementActive(placementManager.getMode() != PlacementMode.NONE);
        }
        // HUD frissítése
        hud.act(delta);

        if (gameState == GameState.RUNNING) {
            forestGrowTimer += delta;
            forestSpreadTimer += delta;

            if (npcBus != null) {
                npcBus.update(delta);
            }

            if (forestGrowTimer >= FOREST_GROW_INTERVAL) {
                forestGrowTimer = 0f;
                map.growForest();
            }
            if (forestSpreadTimer >= FOREST_SPREAD_INTERVAL) {
                forestSpreadTimer = 0f;
                map.ForestSpread();
            }
        }
    }

    public void dispose() {
        map.dispose();
        placementManager.dispose();
        hud.dispose();
    }

    public void setGameState(GameState newState) {
        this.gameState = newState;
    }

    private void requestMainMenu() {
        mainMenuRequested = true;
    }

    public boolean consumeMainMenuRequest() {
        // A kérés egyszer használatos: kiolvasáskor azonnal visszaáll false-ra.
        if (mainMenuRequested) {
            mainMenuRequested = false;
            return true;
        }
        return false;
    }

    private void pauseGame() {
        gameState = GameState.PAUSED;
    }

    private void resumeGame() {
        gameState = GameState.RUNNING;
    }
}
