package io.github.some_example_name.VehicleType;

import com.badlogic.gdx.math.Vector2;
import java.util.ArrayList;

public class Bus extends Vehicle {
    private io.github.some_example_name.Player player;
    private float waitTimer = 0;

    public Bus(ArrayList<Vector2> path, io.github.some_example_name.Player player) {
        // Név, Útvonal, Textúra, Sebesség, Ár, Javítási költség
        super("Városi Busz", path, "bus.png", 80f, 5000, 1500);
        this.player = player;
    }

    @Override
    public void update(float deltaTime) {
        if (path == null || path.isEmpty() || fulfillment <= 0) return; // Ha tönkrement, megáll

        if (waitTimer > 0) {
            waitTimer -= deltaTime;
            return;
        }

        Vector2 target = path.get(currentTargetIndex);
        Vector2 direction = new Vector2(target.x - position.x, target.y - position.y);
        float distanceToTarget = direction.len();
        float movement = speed * deltaTime;

        if (distanceToTarget <= movement) {
            position.set(target.x, target.y);
            
            // Kör vége logika
            if (currentTargetIndex == path.size() - 1) {
                if (player != null) {
                    player.wallet.addIncome(100); // Bevétel
                    lowerFulfillment();           // Elhasználódás
                }
            }
            currentTargetIndex = (currentTargetIndex + 1) % path.size();
        } else {
            rotation = direction.angleDeg();
            direction.nor();
            position.add(direction.scl(movement));
        }
    }
}