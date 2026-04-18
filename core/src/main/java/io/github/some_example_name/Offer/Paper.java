package io.github.some_example_name.Offer;

import io.github.some_example_name.VehicleType.VehicleCategory;

public class Paper extends Material {
    public Paper(int quantity, int price) {
        super(quantity, price);
    }

    @Override
    public VehicleCategory getRequiredVehicleCategory() {
        return VehicleCategory.TRUCK; // A papírbálákat is teherautó szállítja
    }
}