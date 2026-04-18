package io.github.some_example_name.Offer;

import io.github.some_example_name.VehicleType.VehicleCategory;

public class Iron extends Material {
    public Iron(int quantity, int price) {
        super(quantity, price);
    }

    @Override
    public VehicleCategory getRequiredVehicleCategory() {
        // A vas nehéz, tehát teherautó kell hozzá
        return VehicleCategory.TRUCK;
    }
}