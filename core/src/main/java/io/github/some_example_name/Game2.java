package io.github.some_example_name;

import java.util.ArrayList;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;

import io.github.some_example_name.VehicleType.Car;

public class Game2 {
    private Map map;
    private Player player;
    private SpriteBatch batch;
    private ShapeRenderer shapeRenderer;
    private GameState gameState;
    
    // NPC Autó példányosítása
    private Car npcCar; 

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

    public Game2(SpriteBatch batch, ShapeRenderer shapeRenderer) {
        this.batch = batch;
        this.shapeRenderer = shapeRenderer;
        map = new Map();
        player = new Player(0, 0, "Player 1", this);
        gameState = GameState.RUNNING;

        // Az útvonal lekérése a Map osztályból (amit az előbb írtunk meg)
        ArrayList<Vector2> roadPath = map.getRoadCoordinates();
        
        // Autó létrehozása
        npcCar = new Car(roadPath);

        // install input listener for dragging and zooming
        Gdx.input.setInputProcessor(new com.badlogic.gdx.InputAdapter() {
            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                lastDragX = screenX;
                lastDragY = screenY;
                return true;
            }

            @Override
            public boolean touchDragged(int screenX, int screenY, int pointer) {
                int dx = screenX - lastDragX;
                int dy = screenY - lastDragY;
                offsetX += dx;
                offsetY -= dy; // LibGDX Y tengely korrekció
                lastDragX = screenX;
                lastDragY = screenY;
                return true;
            }

            @Override
            public boolean scrolled(float amountX, float amountY) {
                scale -= amountY * SCALE_STEP;
                if (scale < MIN_SCALE) scale = MIN_SCALE;
                if (scale > MAX_SCALE) scale = MAX_SCALE;
                return true;
            }
        });
    }

    public void render() {
        float deltaTime = Gdx.graphics.getDeltaTime();
        
        // 1. Logika frissítése
        if (gameState == GameState.RUNNING) {
            npcCar.update(deltaTime);
        }

        // 2. Számítások a méretezéshez
        float tileSize = Map.TILE_SIZE * scale;

        // 3. Térkép kirajzolása (Ez tartalmazza a batch.begin/end-et a te kódodban)
        map.render(batch, shapeRenderer, offsetX, offsetY, tileSize);

        // 4. Autó kirajzolása (A térkép után, hogy felette legyen)
        batch.begin();
        // Az autót is el kell tolnunk és méreteznünk az offsetX/Y és scale alapján
        npcCar.render(batch, offsetX, offsetY, scale);
        batch.end();
    }

    public void dispose() {
        map.dispose();
        if (npcCar != null) npcCar.dispose();
    }

    public void setGameState(GameState newState) {
        this.gameState = newState;
    }
}