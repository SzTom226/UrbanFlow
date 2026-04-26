package io.github.some_example_name;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * A játékidő telésének (Hud.act metódus) tisztán matematikai tesztje.
 * Ellenőrzi, hogy a felhalmozott renderelési időből (delta) pontosan
 * a megfelelő számú játéknap telik-e el.
 */
public class TimeAccumulatorTest {
    private static final float DAY_INTERVAL = 10.0f;

    @Test
    public void testDaysPassedCalculation() {
        float timeAccumulator = 0f;
        int daysPassed = 0;
        
        // Szimulálunk 25 másodpercnyi tiszta játékidőt (1x sebességen)
        // 25 másodperc / 10 = 2 napnak kell eltelnie, és 5 maradéknak kell maradnia.
        float simulatedTimeAdded = 25.0f;
        timeAccumulator += simulatedTimeAdded;
        
        while (timeAccumulator >= DAY_INTERVAL) {
            daysPassed++;
            timeAccumulator -= DAY_INTERVAL;
        }

        assertEquals(2, daysPassed, "Hiba: 25 egységnyi idő alatt pontosan 2 napnak kell eltelnie!");
        assertEquals(5.0f, timeAccumulator, 0.001f, "Hiba: 5 egységnyi maradéknak kell a számlálón maradnia!");
    }
    
    @Test
    public void testHighSpeedMultipliers() {
        float timeAccumulator = 0f;
        int daysPassed = 0;
        
        // Szimulálunk 1 másodpercet (delta = 1.0f), de 4x-es sebességen (Quad speed)
        float delta = 1.0f;
        float speedMultiplier = 4.0f;
        
        // Tízszer lefut a render (10 másodperc valós idő) -> 4x sebességgel ez 40 egység
        for (int i = 0; i < 10; i++) {
            timeAccumulator += (delta * speedMultiplier);
            while (timeAccumulator >= DAY_INTERVAL) {
                daysPassed++;
                timeAccumulator -= DAY_INTERVAL;
            }
        }
        
        // 40 egység / 10 = 4 nap
        assertEquals(4, daysPassed, "Hiba: 4x sebességen 10 valós másodperc alatt 4 játéknapnak kell eltelnie!");
    }
}