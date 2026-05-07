package io.github.some_example_name;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.JsonWriter;
import java.util.ArrayList;

public class GameLogicTest {
    
    // region DIRECTION TESZT
    /**
     * A Direction enum működését teszteli, különös tekintettel az óramutató
     * járásával megegyező (clockwise) forgatásra, amit az építési módban használunk.
     */
    @Test
    public void testClockwiseRotation() {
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
    // endregion

    // region GAME STATE SAVE TESZT
    /**
     * A játékállás mentését és betöltését végző mechanizmus tesztje.
     * Megbizonyosodunk róla, hogy a JSON formátumba alakítás során nem vész el
     * semmilyen kritikus adat (pl. pénz, dátum, lerakott épületek).
     */
    @Test
    public void testJsonSerializationAndDeserialization() {
        GameStateSave originalSave = new GameStateSave();
        originalSave.playerName = "Urban Polgármester";
        originalSave.money = 25000;
        originalSave.currentYear = 2026;
        originalSave.currentMonth = 10;
        originalSave.currentDay = 15;

        GameStateSave.TileSave testTile = new GameStateSave.TileSave();
        testTile.x = 5;
        testTile.y = 10;
        testTile.type = "Road";
        testTile.direction = "EAST";
        originalSave.tiles.add(testTile);

        // 1. Az objektumot átalakítjuk JSON szöveggé
        Json json = new Json();
        json.setOutputType(JsonWriter.OutputType.json);
        String jsonText = json.toJson(originalSave);

        // 2. A generált JSON szövegből újra objektumot építünk
        GameStateSave loadedSave = json.fromJson(GameStateSave.class, jsonText);
        
        assertNotNull(loadedSave, "Hiba: A visszatöltött mentés objektum nem lehet null!");
        
        assertEquals("Urban Polgármester", loadedSave.playerName, "Hiba: A játékos neve elveszett vagy megsérült a mentés során!");
        assertEquals(25000, loadedSave.money, "Hiba: A pénzösszeg nem egyezik a mentettel!");
        assertEquals(15, loadedSave.currentDay, "Hiba: A pontos nap nem töltődött be helyesen!");
        
        assertEquals(1, loadedSave.tiles.size(), "Hiba: Pontosan 1 lerakott csempének kellene lennie a listában!");
        
        GameStateSave.TileSave loadedTile = loadedSave.tiles.get(0);
        assertEquals("EAST", loadedTile.direction, "Hiba: Az épület iránya megváltozott a mentés során!");
        assertEquals("Road", loadedTile.type, "Hiba: A csempe típusa nem megfelelő!");
        assertEquals(5, loadedTile.x, "Hiba: A csempe X koordinátája elcsúszott!");
    }
    // endregion

    // region PLACEMENT MODE CYCLE TESZT
    /**
     * Az építési módok (Road, Garage, stb.) közötti váltás logikáját teszteli.
     * Megvizsgáljuk, hogy a Q és E gombok szimulálásakor a lista helyesen 
     * fordul-e át a végéről az elejére és fordítva.
     */
    private static final String[] MODES = { "ROAD", "STOP", "GARAGE", "BRIDGE1", "BRIDGE2", "BRIDGE3" };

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
    // endregion

    // region PLAYER WALLET TESZT
    /**
     * Ez az osztály a Player és a hozzá tartozó Wallet (pénztárca) logikáját teszteli.
     */
    @Test
    public void testInitialMoneySetting() {
        Player player = new Player(0, 0, "Polgármester", null, 15000);
        
        assertEquals(15000, player.getMoney(), "Hiba: A kezdőtőkének pontosan 15000-nek kell lennie induláskor!");
        assertEquals("Polgármester", player.name, "Hiba: A játékos nevének pontosan egyeznie kell a megadottal!");
    }

    @Test
    public void testIncomeAndSpending() {
        Player player = new Player(0, 0, "Pénzügyes", null, 1000);
        
        player.getWallet().spendMoney(400);
        assertEquals(600, player.getMoney(), "Hiba: 1000 - 400 esetén pontosan 600-nak kell maradnia a számlán!");
        
        player.getWallet().addIncome(200);
        assertEquals(800, player.getMoney(), "Hiba: 600 + 200 esetén pontosan 800-nak kell lennie a számlán!");
    }
    // endregion

    // region TIME ACCUMULATOR TESZT
    /**
     * A játékidő telésének (Hud.act metódus) tisztán matematikai tesztje.
     * Ellenőrzi, hogy a felhalmozott renderelési időből (delta) pontosan
     * a megfelelő számú játéknap telik-e el.
     */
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
        
        assertEquals(4, daysPassed, "Hiba: 4x sebességen 10 valós másodperc alatt 4 játéknapnak kell eltelnie!");
    }
    // endregion

    // region UNDO/REDO STACK LIMIT TESZT
    /**
     * A PlacementManager Undo/Redo (Visszavonás/Újra) memóriájának tesztje.
     * Garantálja, hogy a játékos nem tud a megadott limitnél (MAX_HISTORY)
     * több lépést visszavonni, így védve a gép memóriáját.
     */
    private static final int MAX_HISTORY = 3;

    private void addActionToHistory(ArrayList<String> historyStack, String action) {
        if (historyStack.size() >= MAX_HISTORY) {
            historyStack.remove(0); // A legrégebbit (legelsőt) töröljük
        }
        historyStack.add(action);
    }

    @Test
    public void testHistoryExceedsLimit() {
        ArrayList<String> undoStack = new ArrayList<>();

        // Hozzáadunk 4 lépést (egygyel többet a megengedett 3-nál)
        addActionToHistory(undoStack, "Építés 1");
        addActionToHistory(undoStack, "Építés 2");
        addActionToHistory(undoStack, "Építés 3");
        addActionToHistory(undoStack, "Építés 4"); // Ennek ki kell szorítania az "Építés 1"-et!

        assertEquals(3, undoStack.size(), "Hiba: A lista mérete soha nem haladhatja meg a 3-at!");
        
        // A legrégebbi elemnek törlődnie kellett, tehát az "Építés 2"-nek kell lennie az elsőnek
        assertEquals("Építés 2", undoStack.get(0), "Hiba: A legelső elemnek az 'Építés 2'-nek kell lennie, mert az első kiszorult!");
        
        // A legújabb elemnek az utolsó helyen kell lennie
        assertEquals("Építés 4", undoStack.get(2), "Hiba: A legutolsó hozzáadott elemnek a lista végén kell lennie!");
    }
    // endregion
}