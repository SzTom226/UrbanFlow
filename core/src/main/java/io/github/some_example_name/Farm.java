package io.github.some_example_name;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import io.github.some_example_name.Offer.Offer;
import io.github.some_example_name.Offer.Produce;
import java.util.ArrayList;

public class Farm extends Tile{
    private Texture farm;
    private ArrayList<Offer> availableOffers;

    public Farm(int x, int y, boolean editable, Direction dir, Texture farm) {
        super(x, y, editable, dir);
        this.farm = farm;
        this.availableOffers = new ArrayList<>();

        availableOffers.add(new Offer(new Produce(120, 420), this, null, 10));
        availableOffers.add(new Offer(new Produce(90, 360), this, null, 12));
        availableOffers.add(new Offer(new Produce(140, 310), this, null, 8));
        availableOffers.add(new Offer(new Produce(75, 260), this, null, 6));
    }
    
    public ArrayList<Offer> getAvailableOffers() {
        return availableOffers;
    }

    @Override
    public void render(SpriteBatch batch, int screenX, int screenY, int tileSize) {
        batch.draw(farm, screenX, screenY, tileSize, tileSize);
    }

    @Override
    public void dispose() {
        farm.dispose();
    }

    @Override
    public int getCost() {
        return 0;
    }

    
    @Override
    public String getTypeName() {
        return "Farm";
    }
}
