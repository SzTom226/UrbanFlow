package io.github.some_example_name.VehicleType;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Vector2;
import io.github.some_example_name.Offer.RouteOffer;
import io.github.some_example_name.OfferState;
import java.util.ArrayList;

public class Bus extends Vehicle {
    private io.github.some_example_name.Player player;
    private float waitTimer = 0;
    private ArrayList<Vector2> stopPoints = new ArrayList<>();
    private RouteOffer assignedRoute = null;

    public Bus(ArrayList<Vector2> path, io.github.some_example_name.Player player) {
        super("Városi Busz", path, "bus.png", 80f, 5000, 1500);
        this.player = player;
    }

    public void assignRoute(RouteOffer route) {
        this.assignedRoute = route;
        this.path = new ArrayList<>(route.getRoute());
        this.currentTargetIndex = 0;
        this.completed = false;
        this.stopPoints.clear();
        if (route.getStopPoints() != null) {
            this.stopPoints.addAll(route.getStopPoints());
        }
        route.setState(OfferState.IN_PROGRESS);
        if (path != null && !path.isEmpty()) {
            this.position = new Vector2(path.get(0).x, path.get(0).y);
        }
    }

    private boolean isStopPoint(Vector2 point) {
        for (Vector2 stop : stopPoints) {
            if (stop.epsilonEquals(point, 1f)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void update(float deltaTime) {
        updateSpeedForCurrentTile();
        if (path == null || path.isEmpty() || fulfillment <= 0 || assignedRoute == null) return;

        // Várakozás a megálló-pontoknál
        if (waitTimer > 0) {
            waitTimer -= deltaTime;
            lowerFulfillment(deltaTime * 3f);
            return;
        }

        Vector2 target = path.get(currentTargetIndex);
        Vector2 direction = new Vector2(target.x - position.x, target.y - position.y);
        float distanceToTarget = direction.len();
        float movement = speed * deltaTime;

        if (distanceToTarget <= movement) {
            position.set(target.x, target.y);
            lowerFulfillment(deltaTime * 3f);

            // Megálló kezelés: várakozás 2 másodpercig
            if (isStopPoint(target)) {
                waitTimer = 2.0f;
            }

            // Kör vége
            if (currentTargetIndex == path.size() - 1) {
                // Pénz kör végén
                if (player != null) {
                    player.wallet.addIncome(assignedRoute.getRewardPerLoop());
                }
                assignedRoute.incrementCompletedLoops();

                // Ellenőrzés: 20 kör után vége
                if (assignedRoute.isComplete()) {
                    assignedRoute.setState(OfferState.UNDELIVERED);
                    assignedRoute = null;
                    path = null;
                    currentTargetIndex = 0;
                    Gdx.app.log("Bus", "Feladat befejezve, 20 kör teljesítve");
                } else {
                    // Újra az elejéről
                    currentTargetIndex = 0;
                    Gdx.app.log("Bus", "Kör vége: " + assignedRoute.getCompletedLoops() + "/" + assignedRoute.getMaxLoops());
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
        return VehicleCategory.BUS;
    }

    public RouteOffer getAssignedRoute() {
        return assignedRoute;
    }

    public boolean hasRouteAssignment() {
        return assignedRoute != null;
    }
}