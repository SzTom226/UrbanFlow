package io.github.some_example_name.VehicleType;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Vector2;
import io.github.some_example_name.Offer.RouteOffer;
import io.github.some_example_name.OfferState;
import java.util.ArrayList;

import io.github.some_example_name.IntersectionHelper;
import io.github.some_example_name.Map;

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
        this.deliveryPath = new ArrayList<>(route.getRoute()); // külön tároljuk!
        this.completed = false;
        this.stopPoints.clear();
        if (route.getStopPoints() != null) {
            this.stopPoints.addAll(route.getStopPoints());
        }
        route.setState(OfferState.IN_PROGRESS);

        if (deliveryPath != null && !deliveryPath.isEmpty() && map != null) {
            Vector2 startPoint = deliveryPath.get(0);
            int startCol = (int)(startPoint.x / Map.TILE_SIZE);
            int startRow = (int)(startPoint.y / Map.TILE_SIZE);
            int currentCol = (int)(position.x / Map.TILE_SIZE);
            int currentRow = (int)(position.y / Map.TILE_SIZE);

            ArrayList<Vector2> toStart = map.buildPathBetweenCoords(
                currentCol, currentRow, startCol, startRow
            );

            if (!toStart.isEmpty()) {
                this.path = toStart;
                this.navigatingToStart = true;
            } else {
                this.path = new ArrayList<>(deliveryPath);
                this.navigatingToStart = false;
            }
            this.currentTargetIndex = 0;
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
            lowerFulfillment(deltaTime * 3f);

            if (currentTargetIndex == path.size() - 1) {
                if (navigatingToStart) {
                    // Megérkezett az indulóponthoz, most kezdi a tényleges útvonalat
                    navigatingToStart = false;
                    this.path = new ArrayList<>(deliveryPath); // deliveryPath, nem path!
                    this.currentTargetIndex = 0;
                } else {
                    // Kör vége
                    if (player != null) {
                        player.wallet.addIncome(assignedRoute.getRewardPerLoop());
                    }
                    assignedRoute.incrementCompletedLoops();
                    if (assignedRoute.isComplete()) {
                        assignedRoute.setState(OfferState.UNDELIVERED);
                        assignedRoute = null;
                        path = null;
                        deliveryPath = null;
                        currentTargetIndex = 0;
                        Gdx.app.log("Bus", "Feladat befejezve, 20 kör teljesítve");
                    } else {
                        // Újra az elejéről
                        currentTargetIndex = 0;
                        Gdx.app.log("Bus", "Kör vége: " + assignedRoute.getCompletedLoops() 
                            + "/" + assignedRoute.getMaxLoops());
                    }
                }
            } else {
                if (!handleIntersectionWait(deltaTime, target)) {
                    return;
                }

                resetIntersectionWait();

                if (!navigatingToStart && isStopPoint(target)) {
                    waitTimer = 2.0f;
                }
                currentTargetIndex++;
            }
        } else {
            rotation = direction.angleDeg();
            direction.nor();
            position.add(direction.scl(movement));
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
        return VehicleCategory.BUS;
    }

    public RouteOffer getAssignedRoute() {
        return assignedRoute;
    }

    public boolean hasRouteAssignment() {
        return assignedRoute != null;
    }
}