package io.github.some_example_name.Offer;

public abstract class CargoType {
    private int quantity;
    private int price;

    public CargoType(int quantity, int price) {
        this.quantity = quantity;
        this.price = price;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
    
}
