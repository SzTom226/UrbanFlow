package io.github.some_example_name.VehicleType;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Vector2;
import io.github.some_example_name.Offer.Offer;
import java.util.ArrayList;

public class Truck extends Vehicle {
    private io.github.some_example_name.Player player;

    public Truck(ArrayList<Vector2> path, io.github.some_example_name.Player player) {
        // Név, Útvonal, Textúra, Sebesség, Ár, Javítási költség
        super("Ifa", path, "truck.jpg", 80f, 5000, 1500);
        this.player = player;
    }

    @Override
    public void update(float deltaTime) {
        updateSpeedForCurrentTile();
        if (path == null || path.isEmpty() || fulfillment <= 0) return; // Ha tönkrement, megáll

        Vector2 target = path.get(currentTargetIndex);
        Vector2 direction = new Vector2(target.x - position.x, target.y - position.y);
        float distanceToTarget = direction.len();
        float movement = speed * deltaTime;

        if (distanceToTarget <= movement) {
            position.set(target.x, target.y);
            lowerFulfillment(deltaTime * 3f);

            if (currentTargetIndex == path.size() - 1) {
                if (player != null) {
                    if (assignedOffer != null) {
                        Offer completedOffer = assignedOffer;
                        player.wallet.addIncome(completedOffer.getReward());
                        completedOffer.setState(io.github.some_example_name.OfferState.UNDELIVERED);
                        assignedOffer = null;
                        Gdx.app.log("Truck", "Kiszállítás kész: " + completedOffer.getCargoType().getClass().getSimpleName() + ", jutalom: " + completedOffer.getReward());
                    } else {
                        player.wallet.addIncome(100);
                    }
                }
                path = null;
                currentTargetIndex = 0;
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