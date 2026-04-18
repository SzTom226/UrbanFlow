package io.github.some_example_name.Offer;

import io.github.some_example_name.VehicleType.VehicleCategory;

public class Steel extends Material {
    public Steel(int quantity, int price) {
        super(quantity, price);
    }

    @Override
    public VehicleCategory getRequiredVehicleCategory() {
        return VehicleCategory.TRUCK; // Az acél nehéz ipari anyag
    }
}