package io.github.some_example_name.Offer;

import io.github.some_example_name.VehicleType.VehicleCategory;

public class Wood extends Material {
    public Wood(int quantity, int price) {
        super(quantity, price);
    }

    @Override
    public VehicleCategory getRequiredVehicleCategory() {
        return VehicleCategory.TRUCK; // Fát IFA-val/teherautóval viszünk
    }
}