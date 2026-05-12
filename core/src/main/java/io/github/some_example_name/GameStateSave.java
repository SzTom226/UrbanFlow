package io.github.some_example_name;

import java.util.ArrayList;

public class GameStateSave {
    public String playerName;
    public int money;
    public int currentYear;
    public int currentMonth;
    public int currentDay;
    public ArrayList<TileSave> tiles = new ArrayList<>();
    public ArrayList<VehicleSave> vehicles = new ArrayList<>();

    // Üres konstruktor a JSON betöltéshez
    public GameStateSave() {}

    public static class TileSave {
        public int x;
        public int y;
        public String type;
        public int treeCount;
        public String direction; // Az irány szöveges tárolásához

        public TileSave() {} // Üres konstruktor ide is
    }

    public static class PointSave {
        public float x, y;
        public PointSave() {}
        public PointSave(float x, float y) { this.x = x; this.y = y; }
    }

    public static class VehicleSave {
        public String type;
        public float x, y;
        public int fulfillment;
        public String assignedOfferId;
        
        // Útvonal adatok mentése
        public ArrayList<PointSave> path = new ArrayList<>();
        public ArrayList<PointSave> deliveryPath = new ArrayList<>();
        public int currentTargetIndex;

        public VehicleSave() {}
    }
}