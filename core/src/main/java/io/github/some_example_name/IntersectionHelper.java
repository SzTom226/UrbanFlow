package io.github.some_example_name;

import com.badlogic.gdx.math.Vector2;
import java.util.ArrayList;

public class IntersectionHelper {

    public static final float INTERSECTION_WAIT_TIME = 1.5f;
    private static final float QUEUE_CHECK_DISTANCE = 30f;

    public static boolean handleIntersectionWait(
            float deltaTime,
            Vector2 currentTarget,
            ArrayList<Vector2> path,
            int currentTargetIndex,
            Map map,
            float[] waitTimerRef,
            boolean[] waitedFlagRef
    ) {
        if (map == null) return true;

        if (!waitedFlagRef[0]) {
            waitedFlagRef[0] = true;

            int nextIndex = currentTargetIndex + 1;
            if (nextIndex >= path.size()) return true;

            Vector2 nextTarget = path.get(nextIndex);

            float rawDx = nextTarget.x - currentTarget.x;
            float rawDy = nextTarget.y - currentTarget.y;
            int dx = rawDx > 0 ? 1 : (rawDx < 0 ? -1 : 0);
            int dy = rawDy > 0 ? 1 : (rawDy < 0 ? -1 : 0);

            if (map.isIntersectionStop(nextTarget.x, nextTarget.y, dx, dy)) {
                waitTimerRef[0] = INTERSECTION_WAIT_TIME;
            }
        }

        if (waitTimerRef[0] > 0) {
            waitTimerRef[0] -= deltaTime;
            return false;
        }

        return true;
    }

    /**
     * Ellenőrzi, hogy a jármű előtt sorban áll-e már valaki,
     * aki megakadályozná a haladást.
     */
    public static boolean isBlockedByQueuedVehicle(
            Object vehicleId,
            Vector2 position,
            Vector2 target
    ) {
        return QueueManager.isBlockedByQueue(vehicleId, position, target, QueueManager.getQueueSpacing());
    }

    public static void reset(float[] waitTimerRef, boolean[] waitedFlagRef) {
        waitTimerRef[0] = 0f;
        waitedFlagRef[0] = false;
    }
}