package io.github.some_example_name;

public abstract class Bridge extends RoadType {
    private int cost;
    private int maxDistance;
    private int speedLimit;

    public Bridge(int x, int y, boolean editable) {
        super(x, y, editable);
    }
}