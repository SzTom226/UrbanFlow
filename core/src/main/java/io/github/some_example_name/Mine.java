package io.github.some_example_name;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import io.github.some_example_name.Offer.Offer;
import io.github.some_example_name.Offer.Iron;
import io.github.some_example_name.Offer.Steel;
import io.github.some_example_name.Offer.Wood;
import io.github.some_example_name.Offer.Paper;
import java.util.ArrayList;

public class Mine extends Tile {
    private Texture mineTexture;
    private ArrayList<Offer> availableOffers;

    public Mine(int x, int y, boolean editable, Direction dir, Texture texture) {
        super(x, y, editable, dir);
        this.mineTexture = texture;
        this.availableOffers = new ArrayList<>();
        
        availableOffers.add(new Offer(new Iron(100, 520), this, null, 10));
        availableOffers.add(new Offer(new Steel(80, 700), this, null, 12));
        availableOffers.add(new Offer(new Wood(120, 350), this, null, 8));
        availableOffers.add(new Offer(new Paper(150, 280), this, null, 6));
    }

    public ArrayList<Offer> getAvailableOffers() {
        return availableOffers;
    }

    @Override
    public void render(SpriteBatch batch, int screenX, int screenY, int tileSize) {
        batch.draw(mineTexture, screenX, screenY, tileSize, tileSize);
    }

    @Override
    public void dispose() {
        // Itt ne dispose-old a textúrát, ha a Main-ből kapja, 
        // különben minden bánya törli a közös textúrát!
    }

    @Override
    public int getCost() { return 0; }

    @Override
    public String getTypeName() { return "Mine"; }
}