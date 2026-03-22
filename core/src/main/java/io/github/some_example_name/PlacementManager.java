package io.github.some_example_name;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class PlacementManager {
    // A lerakható típusok sorrendje E/Q váltáshoz
    private static final PlacementMode[] MODES = {
        PlacementMode.ROAD,
        PlacementMode.STOP,
        PlacementMode.GARAGE
    };

    private PlacementMode mode = PlacementMode.NONE;
    private final Map map;
    private Texture ghostRoad;
    private Texture ghostStop;
    private Texture ghostGarage;
    private Direction direction = Direction.NORTH;

    public PlacementManager(Map map) {
        this.map = map;
        ghostRoad = new Texture("road.png");
        ghostStop = new Texture("stop.png");
        ghostGarage = new Texture("garage.png");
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

        // ESC – kilépés elhelyezési módból
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            mode = PlacementMode.NONE;
            return;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.D)) {
            direction = direction.rotateClockwise();
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.A)) {
            direction = direction.rotateClockwise().rotateClockwise().rotateClockwise();
        }

        // Q / E – váltás a lerakható típusok között
        if (Gdx.input.isKeyJustPressed(Input.Keys.Q)) {
            cycleMode(-1);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.E)) {
            cycleMode(+1);
        }

        // Bal klikk – lerakás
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

        float screenX = offsetX + col * tileSize;
        float screenY = offsetY + row * tileSize;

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
        }
        

        batch.setColor(Color.WHITE);
    }

    private void placeAtMouse(int offsetX, int offsetY, float tileSize) {
        int[] pos = getMouseTilePos(offsetX, offsetY, tileSize);
        int col = pos[0];
        int row = pos[1];

        if (col < 0 || col >= Map.COLS || row < 0 || row >= Map.ROWS) return;

        if (mode == PlacementMode.ROAD) {
            map.placeTile(col, row, new Road(col, row, true, direction));
        } else if (mode == PlacementMode.STOP) {
            map.placeTile(col, row, new Stop(col, row, true, direction));
        } else if (mode == PlacementMode.GARAGE) {
            map.placeTile(col, row, new Garage(col, row, true, direction));
        }
    }

    private int[] getMouseTilePos(int offsetX, int offsetY, float tileSize) {
        int mouseX = Gdx.input.getX();
        int mouseY = Gdx.graphics.getHeight() - Gdx.input.getY();
        int col = (int) ((mouseX - offsetX) / tileSize);
        int row = (int) ((mouseY - offsetY) / tileSize);
        return new int[]{col, row};
    }

    public void dispose() {
        ghostRoad.dispose();
        ghostStop.dispose();
        ghostGarage.dispose();
    }
}