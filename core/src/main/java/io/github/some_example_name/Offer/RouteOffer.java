package io.github.some_example_name.Offer;

import com.badlogic.gdx.math.Vector2;
import io.github.some_example_name.OfferState;
import java.util.ArrayList;

public class RouteOffer {
    private String name;
    private ArrayList<Vector2> route;
    private ArrayList<Vector2> stopPoints;
    private OfferState state;
    private int rewardPerLoop;
    private int maxLoops;
    private int completedLoops;

    public RouteOffer(String name, ArrayList<Vector2> route, ArrayList<Vector2> stopPoints, int rewardPerLoop, int maxLoops) {
        this.name = name;
        this.route = route;
        this.stopPoints = stopPoints;
        this.state = OfferState.UNDELIVERED;
        this.rewardPerLoop = rewardPerLoop;
        this.maxLoops = maxLoops;
        this.completedLoops = 0;
    }

    public boolean isRouteValid() {
        return route != null && !route.isEmpty();
    }

    public String getName() {
        return name;
    }

    public ArrayList<Vector2> getRoute() {
        return route;
    }

    public ArrayList<Vector2> getStopPoints() {
        return stopPoints;
    }

    public OfferState getState() {
        return state;
    }

    public void setState(OfferState state) {
        this.state = state;
    }

    public int getRewardPerLoop() {
        return rewardPerLoop;
    }

    public int getMaxLoops() {
        return maxLoops;
    }

    public int getCompletedLoops() {
        return completedLoops;
    }

    public void setCompletedLoops(int loops) {
        this.completedLoops = loops;
    }

    public void incrementCompletedLoops() {
        this.completedLoops++;
    }

    public boolean isComplete() {
        return completedLoops >= maxLoops;
    }

    public int getTotalReward() {
        return rewardPerLoop * completedLoops;
    }
}
