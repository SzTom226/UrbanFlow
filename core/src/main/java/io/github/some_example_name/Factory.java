package io.github.some_example_name;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import io.github.some_example_name.Offer.Offer;
import io.github.some_example_name.Offer.Paper;
import io.github.some_example_name.Offer.Steel;

import java.util.ArrayList;

public class Factory extends Tile {
    private Texture factory;
    private ArrayList<Offer> availableOffers;

    public Factory(int x, int y, boolean editable, Direction dir, Texture factory) {
        super(x, y, editable, dir);
        this.factory = factory;
        this.availableOffers = new ArrayList<>();
        initAvailableOffers();
    }

    private void initAvailableOffers() {
        availableOffers.add(new Offer(new Paper(80, 520), this, null, 8));
        availableOffers.add(new Offer(new Steel(90, 760), this, null, 10));
        availableOffers.add(new Offer(new Paper(110, 460), this, null, 6));
    }

    public ArrayList<Offer> getAvailableOffers() {
        return availableOffers;
    }

    @Override
    public void render(SpriteBatch batch, int screenX, int screenY, int tileSize) {
        batch.draw(factory, screenX, screenY, tileSize, tileSize);
    }

    @Override
    public void dispose() {
        factory.dispose();
    }

    @Override
    public int getCost() {
        return 0;
    }

    @Override
    public String getTypeName() {
        return "Factory";
    }
}
