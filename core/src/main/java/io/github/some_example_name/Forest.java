package io.github.some_example_name;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class Forest extends Tile {
    private int numberOfTrees;
    private Texture forest;

    public Forest(int x, int y, boolean editable, int numberOfTrees) {
        super(x, y, editable);
        this.numberOfTrees = numberOfTrees;
        switch (numberOfTrees) {
            case 1:
                forest = new Texture("tree1.png");
                break;
            case 2:
                forest = new Texture("tree2.png");
                break;
            case 3:
                forest = new Texture("tree3.png");
                break;
            case 4:
                forest = new Texture("tree4.png");
                break;
            default:
                forest = new Texture("tree4.png");
        }
    }

    /* public void Spreading() {
        if (this.numberOfTrees >= 3) {
            //...
        }
    } */

    @Override
    public void render(SpriteBatch batch, int screenX, int screenY, int tileSize) {
        batch.draw(forest, screenX, screenY, tileSize, tileSize);
    }

    @Override
    public void dispose() {
        forest.dispose();
    }
}