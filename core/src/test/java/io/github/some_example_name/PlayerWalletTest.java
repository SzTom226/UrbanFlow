package io.github.some_example_name;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Ez az osztály a Player és a hozzá tartozó Wallet (pénztárca) logikáját teszteli.
 * Mivel grafika nélkül (Headless módban) tesztelünk, a Game2 referenciát null-ként adjuk át,
 * hiszen itt csak az alapvető matematikai műveletekre vagyunk kíváncsiak.
 */
public class PlayerWalletTest {
    @Test
    public void testInitialMoneySetting() {
        // ELŐKÉSZÍTÉS (Arrange): Létrehozunk egy játékost 15000 HUF kezdőtőkével.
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
}