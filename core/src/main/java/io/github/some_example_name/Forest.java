package io.github.some_example_name;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import java.util.Random;


public class Forest extends Tile {
    private int numberOfTrees;
    private Texture forest;
    private static final Random rnd = new Random();

    public Forest(int x, int y, boolean editable, int numberOfTrees, Direction dir) {
        super(x, y, editable, dir);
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

    @Override
    public void render(SpriteBatch batch, int screenX, int screenY, int tileSize) {
        batch.draw(forest, screenX, screenY, tileSize, tileSize);

        
    }

    @Override
    public void dispose() {
        forest.dispose();
    }

    public void grow() {
        if (numberOfTrees < 4) {
            if (rnd.nextFloat() < 0.5f) {
                numberOfTrees++;
                updateTexture();
            }
        }
    }

    private void updateTexture() {
        forest.dispose();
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

    public int getNumberOfTrees() {
        return this.numberOfTrees;
    }

    @Override
    public int getCost() {
        return 0;
    }

    
    @Override
    public String getTypeName() {
        return "Forest";
    }
}