package io.github.some_example_name;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Az építési módok (Road, Garage, stb.) közötti váltás logikáját teszteli.
 * Megvizsgáljuk, hogy a Q és E gombok szimulálásakor a lista helyesen 
 * fordul-e át a végéről az elejére és fordítva.
 */
public class PlacementModeCycleTest {
    private static final String[] MODES = { "ROAD", "STOP", "GARAGE", "BRIDGE1", "BRIDGE2", "BRIDGE3" };

    // A PlacementManager "cycleMode" metódusának tiszta logikai másolata
    private int getNextIndex(int currentIndex, int direction) {
        return (currentIndex + direction + MODES.length) % MODES.length;
    }

    @Test
    public void testForwardCycling() {
        // Az első elemről (0) lépünk egyet előre (+1, 'E' gomb)
        int next = getNextIndex(0, 1);
        assertEquals(1, next, "Hiba: A 0. indexről az 1-es indexre kell ugrania!");
        assertEquals("STOP", MODES[next], "Hiba: A ROAD után a STOP-nak kell következnie!");

        // Ugrás a lista legvégéről (5) egyet előre (+1) -> Vissza kell térnie a legelejére (0)
        int rollover = getNextIndex(5, 1);
        assertEquals(0, rollover, "Hiba: A lista végéről vissza kell ugrania a 0. indexre!");
        assertEquals("ROAD", MODES[rollover], "Hiba: A BRIDGE3 után újra a ROAD-nak kell jönnie!");
    }

    @Test
    public void testBackwardCycling() {
        // A legelejéről (0) lépünk egyet hátra (-1, 'Q' gomb) -> Ennek a lista legvégére kell ugrania!
        int rollunder = getNextIndex(0, -1);
        assertEquals(5, rollunder, "Hiba: A 0. indexről hátrafelé a lista legvégére (5) kell ugrania!");
        assertEquals("BRIDGE3", MODES[rollunder], "Hiba: A ROAD-ról hátrafele a BRIDGE3-ra kell ugrania!");
    }
}