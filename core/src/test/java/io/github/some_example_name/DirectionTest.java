package io.github.some_example_name;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * A Direction enum működését teszteli, különös tekintettel az óramutató
 * járásával megegyező (clockwise) forgatásra, amit az építési módban használunk.
 */
public class DirectionTest {
    @Test
    public void testClockwiseRotation() {
        // ELŐKÉSZÍTÉS (Arrange): Kezdő irány beállítása ÉSZAK-ra.
        Direction dir = Direction.NORTH;
        
        dir = dir.rotateClockwise();
        assertEquals(Direction.EAST, dir, "Hiba: Északról az óramutató járása szerint Keletre kell fordulnia!");
        
        dir = dir.rotateClockwise();
        assertEquals(Direction.SOUTH, dir, "Hiba: Keletről az óramutató járása szerint Délre kell fordulnia!");
        
        dir = dir.rotateClockwise();
        assertEquals(Direction.WEST, dir, "Hiba: Délről az óramutató járása szerint Nyugatra kell fordulnia!");
        
        dir = dir.rotateClockwise();
        assertEquals(Direction.NORTH, dir, "Hiba: Nyugatról egy teljes kör után újra Északra kell mutatnia!");
    }
}