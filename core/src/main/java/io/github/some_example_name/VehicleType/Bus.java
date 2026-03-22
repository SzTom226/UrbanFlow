package io.github.some_example_name.VehicleType;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import io.github.some_example_name.Player; // Fontos az import!
import java.util.ArrayList;

public class Bus {
    private Texture texture;
    private Vector2 position;
    private float speed = 80f; // LASSÍTVA: 150-ről 80-ra
    private ArrayList<Vector2> path;
    private int currentTargetIndex = 0;
    private Player player; // Referencia a játékosra a fizetéshez

    private float rotation = 0;
    private float waitTimer = 0;

    public Bus(ArrayList<Vector2> path, Player player) {
        this.path = path;
        this.player = player;
        this.texture = new Texture("bus.png");
        
        if (path != null && !path.isEmpty()) {
            this.position = new Vector2(path.get(0).x, path.get(0).y);
        } else {
            this.position = new Vector2(0, 0);
        }
    }

    public void waitSeconds(float seconds) {
        this.waitTimer = seconds;
    }

    public void update(float deltaTime) {
        if (path == null || path.isEmpty()) return;

        if (waitTimer > 0) {
            waitTimer -= deltaTime;
            return; 
        }

        Vector2 target = path.get(currentTargetIndex);
        Vector2 direction = new Vector2(target.x - position.x, target.y - position.y);
        
        float distanceToTarget = direction.len();
        float movement = speed * deltaTime;

        if (distanceToTarget <= movement) {
            position.set(target.x, target.y);
            
            // FIZETÉS LOGIKA: Ha elértük az útvonal utolsó pontját
            if (currentTargetIndex == path.size() - 1) {
                if (player != null && player.wallet != null) {
                    player.wallet.addIncome(100);
                }
            }

            currentTargetIndex = (currentTargetIndex + 1) % path.size();
        } else {
            rotation = direction.angleDeg();
            direction.nor();
            position.add(direction.scl(movement));
        }
    }

    public void render(SpriteBatch batch, float offsetX, float offsetY, float scale) {
        // KISEBB MÉRET: 40-ről 25-re véve
        float size = 25 * scale; 
        
        // POZÍCIÓ KORREKCIÓ: A busz közepe legyen a koordinátán
        // Bus.java részlet (csak ellenőrzésképp, ez már benne van a kódodban)
        float drawX = offsetX + (position.x * scale) - (size / 2);
        float drawY = offsetY + (position.y * scale) - (size / 2);

        batch.draw(
            texture, 
            drawX, drawY,           
            size / 2, size / 2,     
            size, size,             
            1, 1,                   
            rotation - 90,          
            0, 0,                   
            (int)texture.getWidth(), (int)texture.getHeight(), 
            false, false            
        );
    }

    public int getCurrentTargetIndex() {
        return currentTargetIndex;
    }

    public void dispose() {
        if (texture != null) texture.dispose();
    }
}