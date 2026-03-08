package io.github.some_example_name;

public class Forest extends Tile {
    private int numberOfTrees;

    public Forest(int x, int y, boolean editable, int numberOfTrees) {
        super(x, y, editable);
        this.numberOfTrees = numberOfTrees;
    }

    public void Spreading() {
        if (this.numberOfTrees >= 3) {
            //...
        }
    }
}