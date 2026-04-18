package io.github.some_example_name;

import java.util.ArrayList;

import io.github.some_example_name.VehicleType.Vehicle;

public class Player {
    public Wallet wallet;
    public String name;
    private Game2 game;
    public ArrayList<Vehicle> myVehicles = new ArrayList<>();

    public Player(int x, int y, String name, Game2 game, int initialMoney) {
        // A pénztárca kezdőértéke paraméterből jön.
        wallet = new Wallet(initialMoney);
        this.name = name;
        this.game = game;
    }

    public Wallet getWallet() {
        return wallet;
    }

    public int getMoney() {
        return wallet.getMoney();
    }

    public void addVehicle(Vehicle vehicle){
        this.myVehicles.add(vehicle);
    }

    public void removeVehicle(Vehicle vehicle) {
        this.myVehicles.remove(vehicle);
        if (vehicle != null) {
            vehicle.dispose();
        }
    }

    public ArrayList<Vehicle> getMyVehicles(){
        return this.myVehicles;
    }
}
