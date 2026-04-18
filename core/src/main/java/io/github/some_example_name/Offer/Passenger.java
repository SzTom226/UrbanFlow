package io.github.some_example_name.Offer;

import io.github.some_example_name.VehicleType.VehicleCategory;

public class Passenger extends CargoType {
    public Passenger(int quantity, int price) {
        super(quantity, price);
    }

    @Override
    public VehicleCategory getRequiredVehicleCategory() {
        return VehicleCategory.BUS; // Utasokat csak busszal lehet vinni
    }
}