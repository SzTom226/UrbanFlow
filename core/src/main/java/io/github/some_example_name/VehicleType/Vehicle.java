package io.github.some_example_name.VehicleType;

public abstract class Vehicle {
    protected int maxSpeed;
    protected int liveSpeed;

    public Vehicle(int maxSpeed) {
        this.maxSpeed = maxSpeed;
        this.liveSpeed = 0;
    }
    
}
