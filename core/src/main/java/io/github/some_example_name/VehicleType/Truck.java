package io.github.some_example_name.VehicleType;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Vector2;

import io.github.some_example_name.IntersectionHelper;
import io.github.some_example_name.OfferState;
import io.github.some_example_name.OvertakeHelper;

import java.util.ArrayList;

public class Truck extends Vehicle {
    private io.github.some_example_name.Player player;

    public Truck(ArrayList<Vector2> path, io.github.some_example_name.Player player) {
        super("Ifa", path, "truck.jpg", 25f, 5000, 1500);
        this.player = player;
    }

    @Override
    public void update(float deltaTime) {
        updateSpeedForCurrentTile();
        if (path == null || path.isEmpty() || fulfillment <= 0) return;

        Vector2 target = path.get(currentTargetIndex);
        Vector2 directionVec = new Vector2(target.x - position.x, target.y - position.y);
        float distanceToTarget = directionVec.len();
        float movement = speed * deltaTime;

        if (distanceToTarget <= movement) {
            position.set(target.x, target.y);
            lowerFulfillment(deltaTime * 3f);

            // Sorból kilépés a célpont elérésekor
            updateQueueState(false, target, directionVec);

            if (!handleIntersectionWait(deltaTime, target)) {
                // Várakozás közben regisztrálunk a sorba
                if (currentTargetIndex + 1 < path.size()) {
                    Vector2 nextTarget = path.get(currentTargetIndex + 1);
                    Vector2 approach = new Vector2(nextTarget).sub(target);
                    updateQueueState(true, nextTarget, approach);
                }
                return;
            }

            resetIntersectionWait();
            updateQueueState(false, target, directionVec);

            if (currentTargetIndex == path.size() - 1) {
                if (navigatingToStart) {
                    navigatingToStart = false;
                    this.path = new ArrayList<>(deliveryPath);
                    this.currentTargetIndex = 0;
                } else {
                    if (player != null && assignedOffer != null) {
                        if (assignedOffer.getTo() instanceof io.github.some_example_name.City) {
                            ((io.github.some_example_name.City) assignedOffer.getTo()).markDeliveryCompleted();
                        }
                        player.wallet.addIncome(assignedOffer.getReward());
                        assignedOffer.setState(OfferState.UNDELIVERED);
                        Gdx.app.log("Truck", "Kiszállítás kész, jutalom: " + assignedOffer.getReward());
                        assignedOffer = null;
                    }
                    path = null;
                    deliveryPath = null;
                    currentTargetIndex = 0;
                }
            } else {
                currentTargetIndex++;
            }
        } else {
            rotation = directionVec.angleDeg();
            directionVec.nor();
            currentMoveDirection.set(directionVec);

            // Sor-ellenőrzés: ha valaki előttünk áll a sorban, megállunk
            boolean blockedByQueue = IntersectionHelper.isBlockedByQueuedVehicle(
                this, position, target
            );

            if (blockedByQueue) {
                // Megállunk és regisztrálunk a sorba
                Vector2 approach = new Vector2(target).sub(position);
                updateQueueState(true, target, approach);
                // Nem előzünk sorban álláskor
                return;
            }

            updateQueueState(false, target, directionVec);

            // Előzési logika – sorban álláskor nem előzünk
            ArrayList<OvertakeHelper.VehicleSnapshot> snapshots = getOtherVehicleSnapshots();
            overtakeSpeedMultiplier = OvertakeHelper.update(
                position, currentMoveDirection, speed,
                snapshots, overtakeOffset, isOvertaking, deltaTime, map
            );

            position.add(new Vector2(directionVec).scl(movement * overtakeSpeedMultiplier));
            lowerFulfillment(deltaTime * 3f);
        }
    }

    protected boolean handleIntersectionWait(float deltaTime, Vector2 target) {
        return IntersectionHelper.handleIntersectionWait(
            deltaTime, target, path, currentTargetIndex,
            map, intersectionWaitTimer, waitedAtCurrentTile
        );
    }

    protected void resetIntersectionWait() {
        IntersectionHelper.reset(intersectionWaitTimer, waitedAtCurrentTile);
    }

    @Override
    public VehicleCategory getCategory() {
        return VehicleCategory.TRUCK;
    }
}