package io.github.some_example_name;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Vector2;
import io.github.some_example_name.VehicleType.Vehicle;
import java.util.ArrayList;

public class Minimap {
    private float width, height, x, y;
    private final float MARGIN = 20f;
    private final float HUD_Y_OFFSET = 180f;
    private final float MAP_RATIO = 0.25f; 
    private Matrix4 uiMatrix = new Matrix4();

    public void update(float screenWidth, float screenHeight) {
        this.width = screenWidth * MAP_RATIO;
        this.height = this.width; 
        this.x = screenWidth - this.width - MARGIN;
        this.y = HUD_Y_OFFSET + MARGIN;
        
        // Frissítjük a UI mátrixot a pixelpontos rajzoláshoz
        uiMatrix.setToOrtho2D(0, 0, screenWidth, screenHeight);
    }

    public void render(Map map, SpriteBatch batch, ShapeRenderer shapeRenderer, OrthographicCamera mainCamera, ArrayList<Vehicle> vehicles) {
        float miniTileSize = this.width / Map.COLS;

        Matrix4 oldBatchMatrix = batch.getProjectionMatrix().cpy();
        Matrix4 oldShapeMatrix = shapeRenderer.getProjectionMatrix().cpy();

        batch.setProjectionMatrix(uiMatrix);
        shapeRenderer.setProjectionMatrix(uiMatrix);

        // 1. TILE-OK RAJZOLÁSA
        batch.begin();
        map.renderMinimap(batch, miniTileSize, this.x, this.y);
        batch.end();

        float scale = miniTileSize / Map.TILE_SIZE;

        // 2. JÁTÉKOS JÁRMŰVEI
        if (vehicles != null && !vehicles.isEmpty()) {
            batch.begin();
            for (Vehicle v : vehicles) {
                Vector2 vPos = v.getPosition();
                float miniX = this.x + (vPos.x * scale);
                float miniY = this.y + (vPos.y * scale);
                float vehicleSize = 8f;
                batch.draw(v.getTexture(),
                    miniX - vehicleSize / 2, miniY - vehicleSize / 2,
                    vehicleSize / 2, vehicleSize / 2,
                    vehicleSize, vehicleSize,
                    1, 1, v.getRotation() - 90,
                    0, 0, v.getTexture().getWidth(), v.getTexture().getHeight(),
                    false, false);
            }
            batch.end();
        }

        // 3. NPC JÁRMŰVEK
        ArrayList<io.github.some_example_name.VehicleType.Car> npcCars = map.getNpcCars();
        if (npcCars != null && !npcCars.isEmpty()) {
            batch.begin();
            for (io.github.some_example_name.VehicleType.Car car : npcCars) {
                Vector2 carPos = car.getPosition();
                float miniX = this.x + (carPos.x * scale);
                float miniY = this.y + (carPos.y * scale);
                float carSize = 8f;
                batch.draw(car.getTexture(),
                    miniX - carSize / 2, miniY - carSize / 2,
                    carSize / 2, carSize / 2,
                    carSize, carSize,
                    1, 1, car.getRotation() - 90,
                    0, 0, car.getTexture().getWidth(), car.getTexture().getHeight(),
                    false, false);
            }
            batch.end();
        }

        // 4. KERET ÉS VIEWPORT JELZŐ
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.rect(x, y, width, height);

        float worldSizeW = Map.COLS * Map.TILE_SIZE;
        float worldSizeH = Map.ROWS * Map.TILE_SIZE;
        float visibleW = mainCamera.viewportWidth * mainCamera.zoom;
        float visibleH = mainCamera.viewportHeight * mainCamera.zoom;
        float rectW = (visibleW / worldSizeW) * this.width;
        float rectH = (visibleH / worldSizeH) * this.height;
        float camLeft = mainCamera.position.x - visibleW / 2f;
        float camBottom = mainCamera.position.y - visibleH / 2f;
        float rectX = this.x + (camLeft / worldSizeW) * this.width;
        float rectY = this.y + (camBottom / worldSizeH) * this.height;
        shapeRenderer.rect(rectX, rectY, rectW, rectH);
        shapeRenderer.end();

        batch.setProjectionMatrix(oldBatchMatrix);
        shapeRenderer.setProjectionMatrix(oldShapeMatrix);
    }

    public boolean isClicked(float screenX, float screenY) {
        float invY = Gdx.graphics.getHeight() - screenY;
        return screenX >= x && screenX <= x + width && invY >= y && invY <= y + height;
    }

    public Vector2 getMapPositionFromClick(float screenX, float screenY) {
        float invY = Gdx.graphics.getHeight() - screenY;
        float relativeX = (screenX - this.x) / this.width;
        float relativeY = (invY - this.y) / this.height;
        
        float worldX = relativeX * (Map.COLS * Map.TILE_SIZE);
        float worldY = relativeY * (Map.ROWS * Map.TILE_SIZE);
        
        return new Vector2(worldX, worldY);
    }
}