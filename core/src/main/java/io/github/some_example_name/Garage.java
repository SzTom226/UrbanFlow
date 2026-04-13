package io.github.some_example_name;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import io.github.some_example_name.VehicleType.Vehicle;
import io.github.some_example_name.VehicleType.Bus; // Feltételezve, hogy a Bus a Vehicle leszármazottja
import java.util.ArrayList;

public class Garage extends Tile {
    private Texture garage;
    private final int cost = 1500;

    // Statikus lista a megvásárolható járművekről
    private static ArrayList<Vehicle> availableVehicles;

    public Garage(int x, int y, boolean editable, Direction dir) {
        super(x, y, editable, dir);
        garage = new Texture("garage.png");
        
        // Inicializáljuk a katalógust, ha még nem tettük meg
        if (availableVehicles == null) {
            availableVehicles = new ArrayList<>();
            // Itt adhatod hozzá a különböző busz típusokat (név, ár, javítási alapár, sebesség stb.)
            // Példa (a konstruktorod paramétereitől függően):
            // availableVehicles.add(new Bus("Alap Busz", 5000, 1000, 80f));
        }
    }

    public static ArrayList<Vehicle> getAvailableVehicles() {
        return availableVehicles;
    }

    @Override
    public void render(SpriteBatch batch, int screenX, int screenY, int tileSize) {
        float rotation = direction.toRotation();
        batch.draw(garage, screenX, screenY, tileSize / 2f, tileSize / 2f,
            tileSize, tileSize, 1, 1, rotation, 0, 0,
            garage.getWidth(), garage.getHeight(), false, false);
    }

    @Override
    public void dispose() {
        if (garage != null) garage.dispose();
    }

    @Override
    public int getCost() {
        return this.cost;
    }

    @Override
    public String getTypeName() {
        return "Garage";
    }
}