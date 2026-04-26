package io.github.some_example_name;

public abstract class Bridge extends RoadType {

    public Bridge(int x, int y, boolean editable, Direction dir) {
        super(x, y, editable, dir);
    }

    public abstract int getMaxDistance();
    public abstract int getSpeedLimit();
}