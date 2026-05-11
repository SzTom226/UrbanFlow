package io.github.some_example_name;

import com.badlogic.gdx.math.Vector2;
import java.util.ArrayList;

public class OvertakeHelper {

    private static final float DETECTION_DISTANCE = 35f;
    private static final float SIDE_OFFSET = 8f;
    private static final float OVERTAKE_SPEED_BOOST = 1.4f;
    private static final float RETURN_SPEED = 0.05f;

    /**
     * Visszaadja, hogy az adott pozícióban szabad-e előzni.
     * Hídon, kanyarban és kereszteződésben tilos.
     */
    public static boolean isOvertakeAllowed(Vector2 position, Map map) {
        if (map == null) return true;

        int col = (int)(position.x / Map.TILE_SIZE);
        int row = (int)(position.y / Map.TILE_SIZE);

        if (col < 0 || col >= Map.COLS || row < 0 || row >= Map.ROWS) return true;

        Tile tile = map.getTile(col, row);

        // Hídon tilos
        if (tile instanceof Bridge) return false;

        // Úton: kanyarban és kereszteződésben tilos
        if (tile instanceof Road) {
            Road road = (Road) tile;
            RoadVariant variant = road.getVariant();
            if (variant == RoadVariant.TURN) return false;
            if (variant == RoadVariant.T_JUNCTION) return false;
            if (variant == RoadVariant.CROSS) return false;
        }

        return true;
    }

    public static float update(
            Vector2 position,
            Vector2 direction,
            float mySpeed,
            ArrayList<VehicleSnapshot> allVehicles,
            float[] currentOffset,
            boolean[] isOvertaking,
            float deltaTime,
            Map map
    ) {
        if (!isOvertakeAllowed(position, map)) {
            if (Math.abs(currentOffset[0]) > 0.5f) {
                currentOffset[0] *= (1f - RETURN_SPEED * 60f * deltaTime);
            } else {
                currentOffset[0] = 0f;
                isOvertaking[0] = false;
            }
            return 1.0f;
        }

        VehicleSnapshot blocker = findBlocker(position, direction, mySpeed, allVehicles);

        if (blocker != null) {
            isOvertaking[0] = true;
            float targetOffset = SIDE_OFFSET;
            currentOffset[0] += (targetOffset - currentOffset[0]) * 8f * deltaTime;
            return OVERTAKE_SPEED_BOOST;
        } else {
            if (Math.abs(currentOffset[0]) > 0.5f) {
                currentOffset[0] *= (1f - RETURN_SPEED * 60f * deltaTime);
            } else {
                currentOffset[0] = 0f;
                isOvertaking[0] = false;
            }
            return 1.0f;
        }
    }

    public static Vector2 getOffsetPosition(Vector2 position, Vector2 direction, float offset) {
        if (Math.abs(offset) < 0.01f) return position;
        Vector2 perp = new Vector2(-direction.y, direction.x).nor();
        return new Vector2(position).add(perp.scl(offset));
    }

    private static VehicleSnapshot findBlocker(
            Vector2 position,
            Vector2 direction,
            float mySpeed,
            ArrayList<VehicleSnapshot> others
    ) {
        if (direction.len2() < 0.001f) return null;
        Vector2 dirNorm = new Vector2(direction).nor();

        for (VehicleSnapshot other : others) {
            Vector2 toOther = new Vector2(other.position).sub(position);
            float dist = toOther.len();
            if (dist < 1f || dist > DETECTION_DISTANCE) continue;

            float dot = toOther.dot(dirNorm);
            if (dot < 0) continue;

            float lateral = Math.abs(toOther.x * (-dirNorm.y) + toOther.y * dirNorm.x);
            if (lateral > 12f) continue;

            if (other.speed < mySpeed * 0.85f) {
                return other;
            }
        }
        return null;
    }

    public static class VehicleSnapshot {
        public final Vector2 position;
        public final float speed;

        public VehicleSnapshot(Vector2 position, float speed) {
            this.position = new Vector2(position);
            this.speed = speed;
        }
    }
}