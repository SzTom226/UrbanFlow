package io.github.some_example_name;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector3;

import java.util.ArrayList;

public class PlacementManager {
    // A lerakható típusok sorrendje E/Q váltáshoz
    private static final PlacementMode[] MODES = {
        PlacementMode.ROAD,
        PlacementMode.STOP,
        PlacementMode.GARAGE,
        PlacementMode.BRIDGE1,
        PlacementMode.BRIDGE2,
        PlacementMode.BRIDGE3
    };

    private PlacementMode mode = PlacementMode.NONE;
    private final Map map;
    private Texture ghostRoad;
    private Texture ghostStop;
    private Texture ghostGarage;
    private Texture ghostBridge1;
    private Texture ghostBridge2;
    private Texture ghostBridge3;
    private Direction direction = Direction.NORTH;
    private final Player player;
    private final ArrayList<PlacementAction> undoStack = new ArrayList<>();
    private final ArrayList<PlacementAction> redoStack = new ArrayList<>();
    private static final int MAX_HISTORY = 3;
    private OrthographicCamera camera;

    public PlacementManager(Map map, Player player, OrthographicCamera camera) {
        this.map = map;
        this.player = player;
        this.camera = camera;
        ghostRoad = new Texture("road.png");
        ghostStop = new Texture("stop.png");
        ghostGarage = new Texture("garage.png");
        ghostBridge1 = new Texture("bridge1-placeholder.png");
        ghostBridge2 = new Texture("bridge2-placeholder.png");
        ghostBridge3 = new Texture("bridge3-placeholder.png");
    }

    public void setMode(PlacementMode mode) {
        this.mode = mode;
        direction = Direction.NORTH;
    }

    public PlacementMode getMode() {
        return mode;
    }

    public void handleInput(int offsetX, int offsetY, float tileSize) {
        if (mode == PlacementMode.NONE) return;

        // ESC-et már a Game2 kezeli, itt ne foglalkozzunk vele

        if (Gdx.input.isKeyJustPressed(Input.Keys.D)) {
            direction = direction.rotateClockwise().rotateClockwise().rotateClockwise();
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.A)) {
            direction = direction.rotateClockwise();
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.Q)) {
            cycleMode(-1);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.E)) {
            cycleMode(+1);
        }
        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            placeAtMouse(offsetX, offsetY, tileSize);
        }
    }

    private void cycleMode(int direction) {
        int currentIndex = 0;
        for (int i = 0; i < MODES.length; i++) {
            if (MODES[i] == mode) {
                currentIndex = i;
                break;
            }
        }
        // Körkörösen lépteti az indexet
        int nextIndex = (currentIndex + direction + MODES.length) % MODES.length;
        mode = MODES[nextIndex];
    }

    public void renderGhost(SpriteBatch batch, int offsetX, int offsetY, float tileSize) {
        if (mode == PlacementMode.NONE) return;

        int[] pos = getMouseTilePos(offsetX, offsetY, tileSize);
        int col = pos[0];
        int row = pos[1];

        if (col < 0 || col >= Map.COLS || row < 0 || row >= Map.ROWS) return;

        float screenX = col * tileSize;
        float screenY = row * tileSize;

        batch.setColor(1, 1, 1, 0.5f);

        if (mode == PlacementMode.ROAD) {
            float rotation = direction.toRotation();
            batch.draw(ghostRoad,
                screenX, screenY,
                tileSize / 2f, tileSize / 2f,
                tileSize, tileSize,
                1, 1, rotation,
                0, 0,
                ghostRoad.getWidth(), ghostRoad.getHeight(),
                false, false);

        } else if (mode == PlacementMode.STOP) {
            float rotation = direction.toRotation();
            batch.draw(ghostStop,
                screenX, screenY,
                tileSize / 2f, tileSize / 2f,
                tileSize, tileSize,
                1, 1, rotation,
                0, 0,
                ghostStop.getWidth(), ghostStop.getHeight(),
                false, false);

        } else if (mode == PlacementMode.GARAGE) {
            float rotation = direction.toRotation();
            batch.draw(ghostGarage,
                screenX, screenY,
                tileSize / 2f, tileSize / 2f,
                tileSize, tileSize,
                1, 1, rotation,
                0, 0,
                ghostGarage.getWidth(), ghostGarage.getHeight(),
                false, false);

        } else if (mode == PlacementMode.BRIDGE1) {
            float rotation = direction.toRotation();
            batch.draw(ghostBridge1,
                screenX, screenY,
                tileSize / 2f, tileSize / 2f,
                tileSize, tileSize,
                1, 1, rotation,
                0, 0,
                ghostBridge1.getWidth(), ghostBridge1.getHeight(),
                false, false);
                
        } else if (mode == PlacementMode.BRIDGE2) {
            float rotation = direction.toRotation();
            batch.draw(ghostBridge2,
                screenX, screenY,
                tileSize / 2f, tileSize / 2f,
                tileSize, tileSize,
                1, 1, rotation,
                0, 0,
                ghostBridge2.getWidth(), ghostBridge2.getHeight(),
                false, false);

        } else if (mode == PlacementMode.BRIDGE3) {
            float rotation = direction.toRotation();
            batch.draw(ghostBridge3,
                screenX, screenY,
                tileSize / 2f, tileSize / 2f,
                tileSize, tileSize,
                1, 1, rotation,
                0, 0,
                ghostBridge3.getWidth(), ghostBridge3.getHeight(),
                false, false);

        }
        

        batch.setColor(Color.WHITE);
    }

    private void placeAtMouse(int offsetX, int offsetY, float tileSize) {
        int[] pos = getMouseTilePos(offsetX, offsetY, tileSize);
        int col = pos[0];
        int row = pos[1];

        if (!map.canPlaceTile(col, row, mode)) return;

        Tile currentTile = map.getTile(col, row);
        Tile newTile = null;
        Texture roadTex = new Texture("road.png");
        if (mode == PlacementMode.ROAD) {
            newTile = new Road(col, row, true, direction, roadTex);
        } else if (mode == PlacementMode.STOP) {
            newTile = new Stop(col, row, true, direction);
        } else if (mode == PlacementMode.GARAGE) {
            newTile = new Garage(col, row, true, direction);
        } else if (mode == PlacementMode.BRIDGE1) {
            newTile = new BridgeType1(col, row, true, direction);
        } else if (mode == PlacementMode.BRIDGE2) {
            newTile = new BridgeType2(col, row, true, direction);
        } else if (mode == PlacementMode.BRIDGE3) {
            newTile = new BridgeType3(col, row, true, direction);
        }

        if (newTile == null) return;

        int totalCost = newTile.getCost() + map.getDeforestationCost(col, row);

        if (player.getMoney() < totalCost) {
            newTile.dispose();
            return;
        }

        player.getWallet().spendMoney(totalCost);
        map.placeTile(col, row, newTile);
        pushAction(new PlacementAction(col, row, currentTile, newTile, totalCost));
    }

    public void undo() {
        if (undoStack.isEmpty()) return;
        PlacementAction action = undoStack.remove(undoStack.size() - 1);
        map.placeTile(action.col, action.row, action.previousTile);
        if (action.cost > 0) {
            player.getWallet().addIncome(action.cost);
        }
        addRedoAction(action);
    }

    public void redo() {
        if (redoStack.isEmpty()) return;
        PlacementAction action = redoStack.get(redoStack.size() - 1);
        if (player.getMoney() < action.cost) return;
        redoStack.remove(redoStack.size() - 1);
        player.getWallet().spendMoney(action.cost);
        map.placeTile(action.col, action.row, action.newTile);
        addUndoAction(action);
    }

    private void pushAction(PlacementAction action) {
        addUndoAction(action);
        redoStack.clear();
    }

    private void addUndoAction(PlacementAction action) {
        if (undoStack.size() >= MAX_HISTORY) {
            undoStack.remove(0);
        }
        undoStack.add(action);
    }

    private void addRedoAction(PlacementAction action) {
        if (redoStack.size() >= MAX_HISTORY) {
            redoStack.remove(0);
        }
        redoStack.add(action);
    }

    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    public boolean canRedo() {
        return !redoStack.isEmpty();
    }

    private static class PlacementAction {
        final int col;
        final int row;
        final Tile previousTile;
        final Tile newTile;
        final int cost;

        PlacementAction(int col, int row, Tile previousTile, Tile newTile, int cost) {
            this.col = col;
            this.row = row;
            this.previousTile = previousTile;
            this.newTile = newTile;
            this.cost = cost;
        }
    }

    private int[] getMouseTilePos(int offsetX, int offsetY, float tileSize) {
        // Az egér Y koordinátáját a térkép viewport-jához kell igazítani
        // A térkép viewport HUD_HEIGHT-tel feljebb kezdődik
        int mouseX = Gdx.input.getX();
        int mouseY = Gdx.input.getY();
        
        // A kamera unproject figyelembe veszi a viewport-ot,
        // de meg kell adni neki a helyes viewport-ot
        camera.update();
        Vector3 worldPos = new Vector3(mouseX, mouseY, 0);
        
        // Manuálisan állítjuk be a viewport-ot az unproject előtt
        int mapViewportHeight = (int)(Gdx.graphics.getHeight() - Game2.HUD_HEIGHT);
        camera.viewportWidth = Gdx.graphics.getWidth();
        camera.viewportHeight = mapViewportHeight;
        camera.update();
        
        // Az unproject-nél meg kell adni a viewport paramétereket
        worldPos = camera.unproject(worldPos, 
            0,                    // viewport X
            (int)Game2.HUD_HEIGHT, // viewport Y (HUD felett kezdődik)
            Gdx.graphics.getWidth(), 
            mapViewportHeight);
        
        int col = (int)(worldPos.x / tileSize);
        int row = (int)(worldPos.y / tileSize);
        return new int[]{col, row};
    }

    public void dispose() {
        ghostRoad.dispose();
        ghostStop.dispose();
        ghostGarage.dispose();
        ghostBridge1.dispose();
        ghostBridge2.dispose();
        ghostBridge3.dispose();
    }
}