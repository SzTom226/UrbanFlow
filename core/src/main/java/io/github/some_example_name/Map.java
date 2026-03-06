package io.github.some_example_name;

import com.badlogic.gdx.graphics.Texture;

public class Map {
    private Texture grass;

    public Map() {
        // A kép betöltése az assets mappából
        grass = new Texture("grass.png");
    }

    // Pl. egy metódus a rajzoláshoz
    public void render(com.badlogic.gdx.graphics.g2d.SpriteBatch batch, int x, int y) {
        batch.draw(grass, x, y);
    }

    public void dispose() {
        grass.dispose(); // fontos a memória felszabadítás
    }
}
