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

    public CargoType getCargoType() {
        return cargoType;
    }

    public Tile getFrom() {
        return from;
    }

    public Tile getTo() {
        return to;
    }

    public void setTo(Tile to) {
        this.to = to;
    }

    public OfferState getState() {
        return state;
    }

    public void setState(OfferState state) {
        this.state = state;
    }

    public int getReward() {
        return cargoType.getPrice();
    }

    public int getFrequency() {
        return frequency;
    }

    public int getLastCompleted() {
        return lastCompleted;
    }

    public void setLastCompleted(int lastCompleted) {
        this.lastCompleted = lastCompleted;
    }
}