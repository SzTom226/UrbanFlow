package io.github.some_example_name;

public abstract class Tile {
    // UML szerint kell ide egy Images[][] timeOfDay
    private int x;
    private int y;
    private boolean editable;

    public Tile(int x, int y, boolean editable) {
        this.x = x;
        this.y = y;
        this.editable = editable;
    }
} 