package io.github.some_example_name;

import com.badlogic.gdx.math.Vector2;
import java.util.ArrayList;
import java.util.concurrent.CopyOnWriteArrayList;

public class QueueManager {

    private static final float QUEUE_SPACING = 28f;      // Egymás mögötti távolság
    private static final float QUEUE_RADIUS = 40f;       // Ekkora körön belül vizsgálunk
    private static final float STOP_THRESHOLD = 2f;      // Ha ennyinél lassabb, állónak tekintjük


    public static final CopyOnWriteArrayList<WaitingVehicle> waitingVehicles =
        new CopyOnWriteArrayList<>();

    public static void register(Object vehicleId, Vector2 position, Vector2 waitTarget) {
        for (WaitingVehicle wv : waitingVehicles) {
            if (wv.vehicleId == vehicleId) {
                wv.position.set(position);
                wv.waitTarget.set(waitTarget);
                return;
            }
        }
        waitingVehicles.add(new WaitingVehicle(vehicleId, position, waitTarget));
    }

    public static void unregister(Object vehicleId) {
        waitingVehicles.removeIf(wv -> wv.vehicleId == vehicleId);
    }

    /**
     * Megadja, hogy a jármű hányadik a sorban a megadott célpontnál.
     * 0 = első (legközelebb a célhoz), 1 = második, stb.
     */
    public static int getQueuePosition(Object vehicleId, Vector2 waitTarget) {
        int pos = 0;
        for (WaitingVehicle wv : waitingVehicles) {
            if (wv.vehicleId == vehicleId) continue;
            if (wv.waitTarget.dst(waitTarget) > QUEUE_RADIUS) continue;
            pos++;
        }
        return pos;
    }
    
    public static Vector2 getQueuedStopPosition(
            Object vehicleId,
            Vector2 waitTarget,
            Vector2 approach
    ) {
        int queuePos = getQueuePosition(vehicleId, waitTarget);
        if (queuePos == 0) return new Vector2(waitTarget);

        // Visszafelé toljuk a közelítési irány ellenkezőjébe
        Vector2 back = new Vector2(approach).nor().scl(-1f);
        return new Vector2(waitTarget).add(back.scl(queuePos * QUEUE_SPACING));
    }

    /**
     * Ellenőrzi, hogy a jármű előtt (a célpont felé) van-e már álló jármű,
     * akivel ütközne.
     */
    public static boolean isBlockedByQueue(
            Object vehicleId,
            Vector2 position,
            Vector2 target,
            float minDistance
    ) {
        Vector2 toTarget = new Vector2(target).sub(position);
        float distToTarget = toTarget.len();
        if (distToTarget < 0.1f) return false;
        Vector2 dirNorm = new Vector2(toTarget).nor();

        for (WaitingVehicle wv : waitingVehicles) {
            if (wv.vehicleId == vehicleId) continue;

            Vector2 toOther = new Vector2(wv.position).sub(position);
            float dot = toOther.dot(dirNorm);
            if (dot < 0) continue; // mögöttünk

            float dist = toOther.len();
            if (dist > distToTarget + minDistance) continue;

            // Oldalirányú eltérés
            float lateral = Math.abs(toOther.x * (-dirNorm.y) + toOther.y * dirNorm.x);
            if (lateral > 14f) continue;

            if (dist < minDistance) return true;
        }
        return false;
    }

    public static float getQueueSpacing() {
        return QUEUE_SPACING;
    }

    public static class WaitingVehicle {
        public final Object vehicleId;
        public final Vector2 position;
        public final Vector2 waitTarget;

        public WaitingVehicle(Object vehicleId, Vector2 position, Vector2 waitTarget) {
            this.vehicleId = vehicleId;
            this.position = new Vector2(position);
            this.waitTarget = new Vector2(waitTarget);
        }
    }
}