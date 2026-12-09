package io.github.some_example_name.VehicleType;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import io.github.some_example_name.Offer.Offer;
import io.github.some_example_name.OfferState;
import io.github.some_example_name.OvertakeHelper;
import io.github.some_example_name.QueueManager;
import io.github.some_example_name.Map;
import java.util.ArrayList;

public abstract class Vehicle {
    protected Texture texture;
    protected Vector2 position;
    protected float speed;
    protected ArrayList<Vector2> path;
    protected boolean navigatingToStart = false;
    protected int currentTargetIndex = 0;
    protected float rotation = 0;
    protected Offer assignedOffer;
    protected boolean completed = false;
    protected float baseSpeed;
    protected Map map;
    protected ArrayList<Vector2> deliveryPath = null;
    
    // Logikai mezők a garázshoz
    protected String name;
    protected int fulfillment = 100;
    protected int buyPrice;
    protected int repairCost;

    protected float[] intersectionWaitTimer = {0f};
    protected static final float INTERSECTION_WAIT_TIME = 1.5f;
    protected boolean[] waitedAtCurrentTile = {false};

    protected float[] overtakeOffset = {0f};
    protected boolean[] isOvertaking = {false};
    protected float overtakeSpeedMultiplier = 1.0f;
    protected Vector2 currentMoveDirection = new Vector2(1, 0);
    public static ArrayList<OvertakeHelper.VehicleSnapshot> allVehicleSnapshots = new ArrayList<>();

    protected boolean isWaitingInQueue = false;
    protected Vector2 queueStopPosition = null;

    public Vehicle(String name, ArrayList<Vector2> path, String texturePath, float speed, int buyPrice, int repairCost) {
        this.name = name;
        this.path = path;
        this.speed = speed;
        this.baseSpeed = speed;
        this.buyPrice = buyPrice;
        this.repairCost = repairCost;
        this.texture = new Texture(texturePath);
        
        if (path != null && !path.isEmpty()) {
            this.position = new Vector2(path.get(0).x, path.get(0).y);
        } else {
            this.position = new Vector2(0, 0);
        }
    }

    public abstract void update(float deltaTime);

    public void render(SpriteBatch batch, float offsetX, float offsetY, float scale) {
        float size = 25 * scale;
        Vector2 renderPos = getRenderPosition();
        float drawX = offsetX + (renderPos.x * scale) - (size / 2);
        float drawY = offsetY + (renderPos.y * scale) - (size / 2);

        batch.draw(texture, drawX, drawY, size/2, size/2, size, size, 1, 1,
                rotation - 90, 0, 0, texture.getWidth(), texture.getHeight(), false, false);
    }

    public void lowerFulfillment() {
        if (this.fulfillment > 0) this.fulfillment -= 5; // Példa: 5%-ot romlik körönként
    }

    public void setMap(Map map) {
        this.map = map;
    }

    public void lowerFulfillment(float amount) {
        if (amount <= 0) return;
        this.fulfillment = Math.max(0, this.fulfillment - Math.round(amount));
    }

    public int getRepairPrice() {
        return (int)((1.0f - (fulfillment / 100f)) * repairCost);
    }

    public Vector2 getRenderPosition() {
        return OvertakeHelper.getOffsetPosition(position, currentMoveDirection, overtakeOffset[0]);
    }

    public void repair() { this.fulfillment = 100; }

    protected ArrayList<OvertakeHelper.VehicleSnapshot> getOtherVehicleSnapshots() {
        ArrayList<OvertakeHelper.VehicleSnapshot> result = new ArrayList<>();
        for (OvertakeHelper.VehicleSnapshot snap : allVehicleSnapshots) {
            if (snap.position.dst2(position) < 1f) continue;
            result.add(snap);
        }
        return result;
    }

    protected void updateQueueState(boolean waiting, Vector2 waitTarget, Vector2 approach) {
        if (waiting) {
            isWaitingInQueue = true;
            QueueManager.register(this, position, waitTarget);

            // Kiszámítjuk a sor szerinti megállási pozíciót
            queueStopPosition = QueueManager.getQueuedStopPosition(this, waitTarget, approach);
        } else {
            if (isWaitingInQueue) {
                isWaitingInQueue = false;
                queueStopPosition = null;
                QueueManager.unregister(this);
            }
        }
    }

    public void assignOffer(Offer offer, ArrayList<Vector2> path) {
        this.assignedOffer = offer;
        this.deliveryPath = new ArrayList<>(path); // külön tároljuk!
        this.currentTargetIndex = 0;
        this.completed = false;
        if (offer != null) {
            offer.setState(OfferState.IN_PROGRESS);
        }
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

    public void setPath(ArrayList<Vector2> newPath) {
        this.path = newPath;
        this.currentTargetIndex = 0;
        if (newPath != null && !newPath.isEmpty()) {
            this.position = new Vector2(newPath.get(0).x, newPath.get(0).y);
        }
    }

    protected void updateSpeedForCurrentTile() {
        if (map == null) return;
        int limit = map.getSpeedLimitAt(position.x, position.y);
        if (limit >= 0) {
            speed = baseSpeed * (limit / 90f);
        }
        else {
            speed = baseSpeed;
        }
    }

    public boolean isCompleted() {
        return completed;
    }

    public Offer getAssignedOffer() {
        return assignedOffer;
    }

    public boolean hasAssignment() {
        return assignedOffer != null && assignedOffer.getState() == OfferState.IN_PROGRESS;
    }

    // Getterek a UI-hoz
    public String getName() { return name; }
    public int getBuyPrice() { return buyPrice; }
    public int getFulfillment() { return fulfillment; }
    public Vector2 getPosition() { return position; }
    public float getRotation() { return rotation; }
    public Texture getTexture() { return texture; }
    public void dispose() { if (texture != null) texture.dispose(); }

    public abstract VehicleCategory getCategory();

    public float getSpeed() { return speed; }

    public ArrayList<Vector2> getPath() { 
        return path; 
    }
    
    public ArrayList<Vector2> getDeliveryPath() { 
        return deliveryPath; 
    }
    
    public int getCurrentTargetIndex() { 
        return currentTargetIndex; 
    }

    public void restoreRouteState(ArrayList<Vector2> savedPath, ArrayList<Vector2> savedDeliveryPath, int savedIndex) {
        this.path = savedPath;
        this.deliveryPath = savedDeliveryPath;
        this.currentTargetIndex = savedIndex;
    }

    public void restoreAssignedOffer(Offer offer) {
        this.assignedOffer = offer;
        if (offer != null) {
            offer.setState(OfferState.IN_PROGRESS);
        }
    }

    public void setFulfillment(int fulfillment) {
        this.fulfillment = Math.max(0, Math.min(100, fulfillment));
    }
}