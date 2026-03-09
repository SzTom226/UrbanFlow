package io.github.some_example_name;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class Forest extends Tile {
    private int numberOfTrees;
    private Texture forest;

    public Forest(int x, int y, boolean editable, int numberOfTrees) {
        super(x, y, editable);
        this.numberOfTrees = numberOfTrees;
        forest = new Texture("forest.png");
    }

    public void Spreading() {
        if (this.numberOfTrees >= 3) {
            //...
        }
    }

    @Override
    public void render(SpriteBatch batch, int screenX, int screenY, int tileSize) {
        batch.draw(forest, screenX, screenY, tileSize, tileSize);
    }

    @Override
    public void dispose() {
        forest.dispose();
    }
}