package io.github.some_example_name.VehicleType;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;

import io.github.some_example_name.IntersectionHelper;
import io.github.some_example_name.Map;
import java.util.ArrayList;

public class Car {
    private Texture texture;
    private Vector2 position;
    private float speed = 60f;
    private float baseSpeed = 60f;
    private ArrayList<Vector2> path;
    private int currentTargetIndex = 0;
    private float rotation = 0;
    private Map map;

    private float[] intersectionWaitTimer = {0f};
    private boolean[] waitedAtCurrentTile = {false};

    public Car(ArrayList<Vector2> path, Map map) {
        this.path = path;
        this.map = map;
        this.texture = new Texture("car.png");
        if (path != null && !path.isEmpty()) {
            this.position = new Vector2(path.get(0).x, path.get(0).y);
        } else {
            this.position = new Vector2(0, 0);
        }
    }

    public void update(float deltaTime) {
        if (path == null || path.isEmpty()) return;

        // Sebességkorlátozás hídon
        if (map != null) {
            int limit = map.getSpeedLimitAt(position.x, position.y);
            speed = (limit >= 0) ? baseSpeed * (limit / 90f) : baseSpeed;
        }

        Vector2 target = path.get(currentTargetIndex);
        Vector2 direction = new Vector2(target.x - position.x, target.y - position.y);
        float distanceToTarget = direction.len();
        float movement = speed * deltaTime;

        if (distanceToTarget <= movement) {
            position.set(target.x, target.y);

            if (currentTargetIndex == path.size() - 1) {
                if (map != null) {
                    int col = (int)(position.x / Map.TILE_SIZE);
                    int row = (int)(position.y / Map.TILE_SIZE);
                    ArrayList<Vector2> newPath = map.buildRandomPath(col, row);
                    if (newPath != null && !newPath.isEmpty()) {
                        this.path = newPath;
                        this.currentTargetIndex = 0;
                        IntersectionHelper.reset(intersectionWaitTimer, waitedAtCurrentTile);
                    }
                }
            } else {
                // Kereszteződésnél megállás
                if (!IntersectionHelper.handleIntersectionWait(
                        deltaTime, target, path, currentTargetIndex,
                        map, intersectionWaitTimer, waitedAtCurrentTile)) {
                    return; // még vár
                }
                IntersectionHelper.reset(intersectionWaitTimer, waitedAtCurrentTile);
                currentTargetIndex++;
            }
        } else {
            rotation = direction.angleDeg();
            direction.nor();
            position.add(direction.scl(movement));
        }
    }

    public void render(SpriteBatch batch, float offsetX, float offsetY, float scale) {
        float size = 25 * scale;
        float drawX = offsetX + (position.x * scale) - (size / 2);
        float drawY = offsetY + (position.y * scale) - (size / 2);
        batch.draw(texture,
            drawX, drawY,
            size / 2, size / 2,
            size, size,
            1, 1,
            rotation - 90,
            0, 0,
            texture.getWidth(), texture.getHeight(),
            false, false);
    }

    public Vector2 getPosition() { return position; }
    public float getRotation() { return rotation; }
    public Texture getTexture() { return texture; }

    public void dispose() {
        texture.dispose();
    }
}