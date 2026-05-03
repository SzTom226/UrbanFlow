package io.github.some_example_name;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class Road extends RoadType {
    private Texture road;
    private final int cost = 250;
    private RoadVariant variant = RoadVariant.STRAIGHT;

    // Statikus textúrák – egyszer töltjük be, mindenki használja
    private static Texture texStraight;
    private static Texture texTurn;
    private static Texture texT;
    private static Texture texCross;

    public static void loadTextures() {
        texStraight = new Texture("road.png");
        texTurn     = new Texture("kanyar.png"); // csak jobb kanyar kell
        texT        = new Texture("keresztezodes_T.png");
        texCross    = new Texture("keresztezodes_negy_agu.png");
    }

    public static void disposeTextures() {
        if (texStraight != null) texStraight.dispose();
        if (texTurn     != null) texTurn.dispose();
        if (texT        != null) texT.dispose();
        if (texCross    != null) texCross.dispose();
    }

    public Road(int x, int y, boolean editable, Direction dir, Texture ignored) {
        super(x, y, editable, dir);
        road = texStraight != null ? texStraight : new Texture("road.png");
    }

    public void updateVariant(RoadVariant variant, Direction dir) {
        this.variant = variant;
        this.direction = dir;
        switch (variant) {
            case STRAIGHT:   road = texStraight; break;
            case TURN:       road = texTurn;     break;
            case T_JUNCTION: road = texT;        break;
            case CROSS:      road = texCross;    break;
        }
    }

    @Override
    public void render(SpriteBatch batch, int screenX, int screenY, int tileSize) {
        float rotation = direction.toRotation();
        batch.draw(road,
            screenX, screenY,
            tileSize / 2f, tileSize / 2f,
            tileSize, tileSize,
            1, 1, rotation,
            0, 0, road.getWidth(), road.getHeight(), false, false);
    }

    @Override
    public void dispose() { /* statikus textúrákat ne dispose-oljuk itt */ }

    @Override
    public int getCost() { return cost; }

    @Override
    public String getTypeName() { return "Road"; }

    public RoadVariant getVariant() { return variant; }
}