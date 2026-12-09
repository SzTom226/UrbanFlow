package io.github.some_example_name.Offer;

import io.github.some_example_name.VehicleType.VehicleCategory;

public abstract class CargoType {
    private int quantity;
    private int price;

    public CargoType(int quantity, int price) {
        this.quantity = quantity;
        this.price = price;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getPrice() {
        return price;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public abstract VehicleCategory getRequiredVehicleCategory();
    
}
