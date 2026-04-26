package io.github.some_example_name.VehicleType;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Vector2;
import io.github.some_example_name.Offer.Offer;
import io.github.some_example_name.OfferState;
import java.util.ArrayList;

public class Truck extends Vehicle {
    private io.github.some_example_name.Player player;

    public Truck(ArrayList<Vector2> path, io.github.some_example_name.Player player) {
        super("Ifa", path, "truck.jpg", 80f, 5000, 1500);
        this.player = player;
    }

    @Override
    public void update(float deltaTime) {
        updateSpeedForCurrentTile();
        if (path == null || path.isEmpty() || fulfillment <= 0) return;

        Vector2 target = path.get(currentTargetIndex);
        Vector2 direction = new Vector2(target.x - position.x, target.y - position.y);
        float distanceToTarget = direction.len();
        float movement = speed * deltaTime;

        if (distanceToTarget <= movement) {
            position.set(target.x, target.y);
            lowerFulfillment(deltaTime * 3f);

            if (currentTargetIndex == path.size() - 1) {
                if (navigatingToStart) {
                    // Megérkezett az indulóponthoz, most kezdi a tényleges útvonalat
                    navigatingToStart = false;
                    this.path = new ArrayList<>(deliveryPath);
                    this.currentTargetIndex = 0;
                } else {
                    // Kiszállítás kész
                    if (player != null && assignedOffer != null) {
                        player.wallet.addIncome(assignedOffer.getReward());
                        assignedOffer.setState(OfferState.UNDELIVERED);
                        Gdx.app.log("Truck", "Kiszállítás kész, jutalom: " 
                            + assignedOffer.getReward());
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
            rotation = direction.angleDeg();
            direction.nor();
            position.add(direction.scl(movement));
            lowerFulfillment(deltaTime * 3f);
        }
    }

    @Override
    public VehicleCategory getCategory() {
        return VehicleCategory.TRUCK;
    }
}