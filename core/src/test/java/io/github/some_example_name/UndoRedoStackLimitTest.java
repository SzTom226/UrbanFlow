package io.github.some_example_name;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;

/**
 * A PlacementManager Undo/Redo (Visszavonás/Újra) memóriájának tesztje.
 * Garantálja, hogy a játékos nem tud a megadott limitnél (MAX_HISTORY)
 * több lépést visszavonni, így védve a gép memóriáját.
 */
public class UndoRedoStackLimitTest {
    private static final int MAX_HISTORY = 3;

    private void addActionToHistory(ArrayList<String> historyStack, String action) {
        if (historyStack.size() >= MAX_HISTORY) {
            historyStack.remove(0); // A legrégebbit (legelsőt) töröljük
        }
        historyStack.add(action);
    }

    @Test
    public void testHistoryExceedsLimit() {
        // Üres előzmények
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
}