package io.github.some_example_name.VehicleType;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import java.util.ArrayList;

public class Car {
    private Texture texture;
    private Vector2 position;
    private float speed = 100f; // pixel per másodperc
    private ArrayList<Vector2> path;
    private int currentTargetIndex = 0;

    public Car(ArrayList<Vector2> path) {
        this.path = path;
        this.texture = new Texture("car.png");
        // Kezdőpozíció az első út-csempén
        if (!path.isEmpty()) {
            this.position = new Vector2(path.get(0).x, path.get(0).y);
        } else {
            this.position = new Vector2(0, 0);
        }
    }

    public void update(float deltaTime) {
        if (path.isEmpty()) return;

        Vector2 target = path.get(currentTargetIndex);
        Vector2 direction = new Vector2(target.x - position.x, target.y - position.y);
        
        float distanceToTarget = direction.len();
        float movement = speed * deltaTime;

        if (distanceToTarget <= movement) {
            // Megérkeztünk a ponthoz, jöhet a következő
            position.set(target.x, target.y);
            currentTargetIndex = (currentTargetIndex + 1) % path.size(); // Végtelen loop
        } else {
            // Haladás a cél felé
            direction.nor(); // egységvektor
            position.add(direction.scl(movement));
        }
    }

    public void render(SpriteBatch batch, float offsetX, float offsetY, float scale) {
        // A pozíciót beszorozzuk a skálázással és hozzáadjuk az eltolást
        float drawX = offsetX + (position.x * scale);
        float drawY = offsetY + (position.y * scale);
        float size = 40 * scale; // Az autó is legyen nagyobb, ha belenagyítasz

        batch.draw(texture, drawX, drawY, size, size);
    }

    public void dispose() {
        texture.dispose();
    }
}
