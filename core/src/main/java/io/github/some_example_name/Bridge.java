package io.github.some_example_name;

public abstract class Bridge extends RoadType {
    private int cost;
    private int maxDistance;
    private int speedLimit;

    public Bridge(int x, int y, boolean editable, Direction dir) {
        super(x, y, editable, dir);
        this.cost = 1000;
        this.maxDistance = 5;
        this.speedLimit = 60;
    }
}