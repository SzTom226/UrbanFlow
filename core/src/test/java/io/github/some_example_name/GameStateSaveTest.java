package io.github.some_example_name;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.JsonWriter;

/**
 * A játékállás mentését és betöltését végző mechanizmus tesztje.
 * Megbizonyosodunk róla, hogy a JSON formátumba alakítás során nem vész el
 * semmilyen kritikus adat (pl. pénz, dátum, lerakott épületek).
 */
public class GameStateSaveTest {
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

        // 1. MENTÉS (Act): Az objektumot átalakítjuk JSON szöveggé (ahogy a játék is teszi)
        Json json = new Json();
        json.setOutputType(JsonWriter.OutputType.json);
        String jsonText = json.toJson(originalSave);

        // 2. BETÖLTÉS (Act): A generált JSON szövegből újra objektumot építünk
        GameStateSave loadedSave = json.fromJson(GameStateSave.class, jsonText);
        
        // Ellenőrizzük, hogy egyáltalán létrejött-e az objektum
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
}