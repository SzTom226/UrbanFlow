package io.github.some_example_name;

public enum Direction {
    NORTH, EAST, SOUTH, WEST;

    public Direction rotateClockwise() {
        return values()[(ordinal() + 1) % 4];
    }

    public float toRotation() {
        switch (this) {
            case NORTH: return 0f;
            case EAST: return 90f;
            case SOUTH: return 180f;
            case WEST: return 270f;
            default: return 0f;
        }
    }
}
