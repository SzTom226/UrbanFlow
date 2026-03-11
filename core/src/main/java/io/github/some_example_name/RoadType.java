package io.github.some_example_name;



public abstract class RoadType extends Tile {
        protected boolean horizontal;

        public RoadType(int x, int y, boolean editable, boolean horizontal) {
            super(x, y, editable);
            this.horizontal = horizontal;
    }
    public boolean isHorizontal() {
        return horizontal;
    }
}