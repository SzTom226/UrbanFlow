package io.github.some_example_name.Offer;

import io.github.some_example_name.OfferState;
import io.github.some_example_name.Tile;

public class Offer {
    private CargoType cargoType;
    private Tile from;
    private Tile to;
    private OfferState state;
    private int frequency;
    private int lastCompleted;

    public Offer(CargoType cargoType, Tile from, Tile to, int frequency) {
        this.cargoType = cargoType;
        this.from = from;
        this.to = to;
        this.state = OfferState.UNDELIVERED;
        this.frequency = frequency;
        this.lastCompleted = 0;
    }


}
