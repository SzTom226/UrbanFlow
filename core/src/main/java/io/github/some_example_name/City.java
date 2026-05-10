package io.github.some_example_name;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import io.github.some_example_name.Offer.Offer;
import io.github.some_example_name.Offer.Paper;
import io.github.some_example_name.Offer.Steel;

import java.util.ArrayList;
import java.util.Random;

public class City extends Tile {
    private Texture cityTexture;
    private ArrayList<Offer> demandOffers;
    private String name;
    private int completedDeliveries = 0;
    private Random rnd = new Random();

    public City(int x, int y, boolean editable, Direction dir, Texture cityTexture) {
        super(x, y, editable, dir);
        this.cityTexture = cityTexture;
        this.name = "Város (" + x + "," + y + ")";
        this.demandOffers = new ArrayList<>();
        initDemandOffers();
    }

    private void initDemandOffers() {
        demandOffers.add(new Offer(new Paper(90 + rnd.nextInt(40), 520 + rnd.nextInt(120)), null, this, 8));
        demandOffers.add(new Offer(new Steel(70 + rnd.nextInt(30), 680 + rnd.nextInt(160)), null, this, 10));
        demandOffers.add(new Offer(new Paper(60 + rnd.nextInt(50), 420 + rnd.nextInt(100)), null, this, 6));
    }

    public ArrayList<Offer> getDemandOffers() {
        return demandOffers;
    }

    public void markDeliveryCompleted() {
        completedDeliveries++;
    }

    public boolean hasReceivedDelivery() {
        return completedDeliveries > 0;
    }

    public String getCityName() {
        return name;
    }

    @Override
    public String getTypeName() {
        return "City";
    }

    @Override
    public void render(SpriteBatch batch, int screenX, int screenY, int tileSize) {
        batch.draw(cityTexture, screenX, screenY, tileSize, tileSize);
    }

    @Override
    public void dispose() {
        cityTexture.dispose();
    }

    @Override
    public int getCost() {
        return 0;
    }
}
