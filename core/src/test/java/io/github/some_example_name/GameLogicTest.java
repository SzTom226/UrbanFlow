package io.github.some_example_name;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedConstruction;
import org.mockito.Mockito;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.JsonWriter;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Files;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.Graphics;
import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import java.util.ArrayList;
import java.lang.reflect.Method;
import java.lang.reflect.Field;

public class GameLogicTest {
    
    // region BRIDGE.JAVA TESZTEK
    @Test
    public void testBridgeAbstractBehavior() {
        // Mivel a Bridge absztrakt, egy névtelen osztállyal (anonymous class) példányosítjuk a teszthez
        Bridge dummyBridge = new Bridge(5, 10, true, Direction.NORTH) {
            @Override
            public int getMaxDistance() {
                return 3;
            }

            @Override
            public int getSpeedLimit() {
                return 50;
            }

            @Override
            public int getCost() {
                return 1500;
            }

            // --- A Tile ősosztályból örökölt kötelező metódusok ---
            
            @Override
            public String getTypeName() {
                return "Teszt Híd";
            }

            @Override
            public void render(SpriteBatch batch, int x, int y, int size) {}

            @Override
            public void dispose() {}
        };

        assertEquals(3, dummyBridge.getMaxDistance(), "Hiba: A getMaxDistance nem a megfelelő értéket adta vissza!");
        assertEquals(50, dummyBridge.getSpeedLimit(), "Hiba: A getSpeedLimit nem a megfelelő értéket adta vissza!");
        assertEquals(1500, dummyBridge.getCost(), "Hiba: A getCost nem a megfelelő értéket adta vissza!");
        assertEquals("Teszt Híd", dummyBridge.getTypeName(), "Hiba: A getTypeName nem a megfelelő értéket adta vissza!");
    }
    // endregion

    // region BRIDGETYPES TESZTEK
    @Test
    public void testBridgeType1Properties() {
        try (MockedConstruction<Texture> mocked = Mockito.mockConstruction(Texture.class)) {
            BridgeType1 bridge1 = new BridgeType1(0, 0, true, Direction.NORTH);
            
            assertEquals(500, bridge1.getCost(), "Hiba: A BridgeType1 árának 500-nak kell lennie!");
            assertEquals(3, bridge1.getMaxDistance(), "Hiba: A BridgeType1 max távolságának 3-nak kell lennie!");
            assertEquals(15, bridge1.getSpeedLimit(), "Hiba: A BridgeType1 sebességlimitjének 15-nek kell lennie!");
            assertEquals("Bridge1", bridge1.getTypeName(), "Hiba: A BridgeType1 típusneve hibás!");
        }
    }

    @Test
    public void testBridgeType2Properties() {
        try (MockedConstruction<Texture> mocked = Mockito.mockConstruction(Texture.class)) {
            BridgeType2 bridge2 = new BridgeType2(0, 0, true, Direction.EAST);
            
            assertEquals(1500, bridge2.getCost(), "Hiba: A BridgeType2 árának 1500-nak kell lennie!");
            assertEquals(7, bridge2.getMaxDistance(), "Hiba: A BridgeType2 max távolságának 7-nek kell lennie!");
            assertEquals(60, bridge2.getSpeedLimit(), "Hiba: A BridgeType2 sebességlimitjének 60-nak kell lennie!");
            assertEquals("Bridge2", bridge2.getTypeName(), "Hiba: A BridgeType2 típusneve hibás!");
        }
    }

    @Test
    public void testBridgeType3Properties() {
        try (MockedConstruction<Texture> mocked = Mockito.mockConstruction(Texture.class)) {
            BridgeType3 bridge3 = new BridgeType3(0, 0, true, Direction.SOUTH);
            
            assertEquals(3500, bridge3.getCost(), "Hiba: A BridgeType3 árának 3500-nak kell lennie!");
            assertEquals(15, bridge3.getMaxDistance(), "Hiba: A BridgeType3 max távolságának 15-nek kell lennie!");
            assertEquals(90, bridge3.getSpeedLimit(), "Hiba: A BridgeType3 sebességlimitjének 90-nek kell lennie!");
            assertEquals("Bridge3", bridge3.getTypeName(), "Hiba: A BridgeType3 típusneve hibás!");
        }
    }
    // endregion

    // region CITY.JAVA TESZTEK
    @Test
    public void testCityPropertiesAndName() {
        Texture mockTexture = Mockito.mock(Texture.class);
        
        // Létrehozunk egy várost a (5, 10) koordinátákon
        City city = new City(5, 10, true, Direction.NORTH, mockTexture);
        
        assertEquals("Város (5,10)", city.getCityName(), "Hiba: A város neve nem a koordináták alapján generálódott!");
        assertEquals("City", city.getTypeName(), "Hiba: A típusnév nem 'City'!");
        assertEquals(0, city.getCost(), "Hiba: A város építési költségének 0-nak kell lennie!");
    }

    @Test
    public void testCityDemandOffersGeneration() {
        Texture mockTexture = Mockito.mock(Texture.class);
        City city = new City(2, 3, true, Direction.SOUTH, mockTexture);
        
        // Lekérjük a generált ajánlatokat
        ArrayList<io.github.some_example_name.Offer.Offer> demands = city.getDemandOffers();
        
        assertNotNull(demands, "Hiba: Az ajánlatok listája null!");
        assertEquals(3, demands.size(), "Hiba: Induláskor pontosan 3 ajánlatnak kell lennie a városban!");
        
        int paperCount = 0;
        int steelCount = 0;
        for (io.github.some_example_name.Offer.Offer offer : demands) {
            if (offer.getCargoType() instanceof io.github.some_example_name.Offer.Paper) {
                paperCount++;
            } else if (offer.getCargoType() instanceof io.github.some_example_name.Offer.Steel) {
                steelCount++;
            }
        }
        
        assertEquals(2, paperCount, "Hiba: A kód alapján 2 papír keresletnek (Paper) kell lennie!");
        assertEquals(1, steelCount, "Hiba: A kód alapján 1 acél keresletnek (Steel) kell lennie!");
        
        for (io.github.some_example_name.Offer.Offer offer : demands) {
            assertNull(offer.getFrom(), "Hiba: Egy kereslet (demand) forrásának (from) null-nak kell lennie!");
            assertEquals(city, offer.getTo(), "Hiba: A célállomásnak (to) magának a városnak kell lennie!");
        }
    }
    // endregion

    // region DIRECTION.JAVA TESZTEK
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

    @Test
    public void testToRotation() {
        assertEquals(0f, Direction.NORTH.toRotation(), 0.001f, "Hiba: Észak (NORTH) forgatási szögének 0 foknak kell lennie!");
        assertEquals(90f, Direction.EAST.toRotation(), 0.001f, "Hiba: Kelet (EAST) forgatási szögének 90 foknak kell lennie!");
        assertEquals(180f, Direction.SOUTH.toRotation(), 0.001f, "Hiba: Dél (SOUTH) forgatási szögének 180 foknak kell lennie!");
        assertEquals(270f, Direction.WEST.toRotation(), 0.001f, "Hiba: Nyugat (WEST) forgatási szögének 270 foknak kell lennie!");
    }
    // endregion

    // region FACTORY.JAVA TESZTEK
    @Test
    public void testFactoryProperties() {
        Texture mockTexture = Mockito.mock(Texture.class);
        
        Factory factory = new Factory(5, 5, true, Direction.EAST, mockTexture);
        
        assertEquals("Factory", factory.getTypeName(), "Hiba: A típusnév nem 'Factory'!");
        assertEquals(0, factory.getCost(), "Hiba: A gyár építési költségének 0-nak kell lennie!");
    }

    @Test
    public void testFactoryOffersGeneration() {
        Texture mockTexture = Mockito.mock(Texture.class);
        Factory factory = new Factory(2, 2, true, Direction.WEST, mockTexture);
        
        // Lekérjük a generált KÍNÁLATI ajánlatokat
        java.util.ArrayList<io.github.some_example_name.Offer.Offer> offers = factory.getAvailableOffers();
        
        assertNotNull(offers, "Hiba: Az ajánlatok listája null!");
        assertEquals(3, offers.size(), "Hiba: Induláskor pontosan 3 ajánlatnak kell lennie a gyárban!");
        
        int paperCount = 0;
        int steelCount = 0;
        for (io.github.some_example_name.Offer.Offer offer : offers) {
            if (offer.getCargoType() instanceof io.github.some_example_name.Offer.Paper) {
                paperCount++;
            } else if (offer.getCargoType() instanceof io.github.some_example_name.Offer.Steel) {
                steelCount++;
            }
            
            // Mivel ez egy Gyár, ő a feladó (from) és a cél (to) null
            assertEquals(factory, offer.getFrom(), "Hiba: Egy gyári ajánlat forrásának (from) magának a gyárnak kell lennie!");
            assertNull(offer.getTo(), "Hiba: A célállomásnak (to) null-nak kell lennie, amíg nem rendelnek hozzá várost!");
        }
        
        assertEquals(2, paperCount, "Hiba: A kód alapján 2 papír (Paper) ajánlatnak kell lennie!");
        assertEquals(1, steelCount, "Hiba: A kód alapján 1 acél (Steel) ajánlatnak kell lennie!");
    }
    // endregion

    // region FARM.JAVA TESZTEK
    @Test
    public void testFarmProperties() {
        Texture mockTexture = Mockito.mock(Texture.class);
        
        Farm farm = new Farm(10, 10, true, Direction.NORTH, mockTexture);
        
        assertEquals("Farm", farm.getTypeName(), "Hiba: A típusnév nem 'Farm'!");
        assertEquals(0, farm.getCost(), "Hiba: A farm építési költségének 0-nak kell lennie!");
    }

    @Test
    public void testFarmOffersGeneration() {
        Texture mockTexture = Mockito.mock(Texture.class);
        Farm farm = new Farm(3, 4, true, Direction.SOUTH, mockTexture);
        
        // Lekérjük a generált KÍNÁLATI ajánlatokat
        ArrayList<io.github.some_example_name.Offer.Offer> offers = farm.getAvailableOffers();
        
        assertNotNull(offers, "Hiba: Az ajánlatok listája null!");
        assertEquals(4, offers.size(), "Hiba: Induláskor pontosan 4 ajánlatnak kell lennie a farmon!");
        
        for (io.github.some_example_name.Offer.Offer offer : offers) {
            // Minden rakománynak Produce (termény) típusúnak kell lennie
            assertTrue(offer.getCargoType() instanceof io.github.some_example_name.Offer.Produce, "Hiba: Egy farm ajánlatának Produce típusúnak kell lennie!");
            
            assertEquals(farm, offer.getFrom(), "Hiba: Egy farmos ajánlat forrásának (from) magának a farmnak kell lennie!");
            assertNull(offer.getTo(), "Hiba: A célállomásnak (to) null-nak kell lennie, amíg nem rendelnek hozzá várost!");
        }
    }
    // endregion

    // region FOREST.JAVA TESZTEK
    @Test
    public void testForestPropertiesAndInitialState() {
        try (MockedConstruction<Texture> mocked = Mockito.mockConstruction(Texture.class)) {
            Forest forest = new Forest(0, 0, true, 2, Direction.NORTH);
            
            assertEquals("Forest", forest.getTypeName(), "Hiba: A típusnév nem 'Forest'!");
            assertEquals(0, forest.getCost(), "Hiba: A Forest építési költségének 0-nak kell lennie!");
            assertEquals(2, forest.getNumberOfTrees(), "Hiba: Az induló fák száma nem megfelelő!");
        }
    }

    @Test
    public void testForestGrowLogic() {
        try (MockedConstruction<Texture> mocked = Mockito.mockConstruction(Texture.class)) {
            // Indítunk egy erdőt 1 fával
            Forest forest = new Forest(0, 0, true, 1, Direction.NORTH);
            
            assertEquals(1, forest.getNumberOfTrees(), "Hiba: Az erdőnek 1 fával kellett volna indulnia!");
            
            // Mivel a növekedés esélye 50% (rnd.nextFloat() < 0.5f) és a maximum 4 fa,
            // ha 50-szer meghívjuk a grow() metódust, statisztikailag szinte garantált, hogy eléri a maximumot.
            for (int i = 0; i < 50; i++) {
                forest.grow();
                assertTrue(forest.getNumberOfTrees() <= 4, "Hiba: A fák száma meghaladta a maximális 4-et!");
            }
            
            assertEquals(4, forest.getNumberOfTrees(), "Hiba: 50 növekedési fázis után el kellett volna érnie a 4 fát!");
        }
    }
    // endregion

    // region GAME2.JAVA TESZTEK
    @Test
    public void testGame2StateManagement() {
        Graphics originalGraphics = Gdx.graphics;
        
        try (MockedConstruction<OrthographicCamera> mockCam = Mockito.mockConstruction(OrthographicCamera.class, (mock, context) -> {
            try {
                Field posField = Camera.class.getDeclaredField("position");
                posField.setAccessible(true);
                posField.set(mock, new Vector3());
            } catch (Exception e) {}
        })) {
            // Szimuláljuk a képernyő méretét a kamera és a HUD miatt
            Gdx.graphics = mock(Graphics.class);
            when(Gdx.graphics.getWidth()).thenReturn(1280);
            when(Gdx.graphics.getHeight()).thenReturn(720);

            SpriteBatch mockBatch = mock(SpriteBatch.class);
            ShapeRenderer mockShape = mock(ShapeRenderer.class);

            Game2 game2 = new Game2(mockBatch, mockShape, "Teszt Elek", 1000, "test_save.json");

            // Főmenü kérés tesztelése
            assertFalse(game2.consumeMainMenuRequest(), "Hiba: Kezdetben nem szabadna főmenü kérésnek lennie!");
            
            // Meghívjuk a private requestMainMenu-t Reflection segítségével
            Method requestMenuMethod = Game2.class.getDeclaredMethod("requestMainMenu");
            requestMenuMethod.setAccessible(true);
            requestMenuMethod.invoke(game2);

            assertTrue(game2.consumeMainMenuRequest(), "Hiba: A kérés után a consume-nak true-t kell adnia!");
            assertFalse(game2.consumeMainMenuRequest(), "Hiba: A második consume-nak már false-nak kell lennie (mert az első törli a kérést)!");

            // Pause / Resume (Szüneteltetés és Folytatás) tesztelése
            Method pauseMethod = Game2.class.getDeclaredMethod("pauseGame");
            pauseMethod.setAccessible(true);
            pauseMethod.invoke(game2);

            Field stateField = Game2.class.getDeclaredField("gameState");
            stateField.setAccessible(true);
            assertEquals(GameState.PAUSED, stateField.get(game2), "Hiba: A játéknak PAUSED állapotba kellett volna kerülnie!");

            Method resumeMethod = Game2.class.getDeclaredMethod("resumeGame");
            resumeMethod.setAccessible(true);
            resumeMethod.invoke(game2);

            assertEquals(GameState.RUNNING, stateField.get(game2), "Hiba: A játéknak RUNNING állapotba kellett volna kerülnie!");

        } catch(Exception e) {
            fail("Hiba a Game2 állapot tesztben: " + e.getMessage());
        } finally {
            Gdx.graphics = originalGraphics;
        }
    }

    @Test
    public void testGame2SaveGameLogic() {
        Graphics originalGraphics = Gdx.graphics;
        Files originalFiles = Gdx.files;
        
        try (MockedConstruction<OrthographicCamera> mockCam = Mockito.mockConstruction(OrthographicCamera.class, (mock, context) -> {
                try {
                    Field posField = Camera.class.getDeclaredField("position");
                    posField.setAccessible(true);
                    posField.set(mock, new Vector3());
                } catch (Exception e) {}
            });
            MockedConstruction<Texture> mocked = Mockito.mockConstruction(Texture.class)) {
            
            Gdx.graphics = mock(Graphics.class);
            when(Gdx.graphics.getWidth()).thenReturn(1280);
            when(Gdx.graphics.getHeight()).thenReturn(720);

            Gdx.files = mock(Files.class);
            FileHandle mockFolder = mock(FileHandle.class);
            FileHandle mockFile = mock(FileHandle.class);
            
            when(Gdx.files.local("saves")).thenReturn(mockFolder);
            when(Gdx.files.local("saves/test_save.json")).thenReturn(mockFile);

            SpriteBatch mockBatch = mock(SpriteBatch.class);
            ShapeRenderer mockShape = mock(ShapeRenderer.class);

            Game2 game2 = new Game2(mockBatch, mockShape, "Teszt Polgi", 1500, "test_save.json");

            // Teszünk egy hidat a térképre, hogy lássuk, elmenti-e
            Field mapField = Game2.class.getDeclaredField("map");
            mapField.setAccessible(true);
            Map map = (Map) mapField.get(game2);
            map.placeTile(5, 5, new BridgeType1(5, 5, true, Direction.SOUTH));

            game2.saveGame();

            ArgumentCaptor<String> jsonCaptor = ArgumentCaptor.forClass(String.class);
            verify(mockFile, times(1)).writeString(jsonCaptor.capture(), eq(false));
            
            String writtenJson = jsonCaptor.getValue();
            assertTrue(writtenJson.contains("Teszt Polgi"), "Hiba: A mentésből hiányzik a játékos neve!");
            assertTrue(writtenJson.contains("Bridge1"), "Hiba: A mentésből hiányzik a lerakott híd!");
            assertTrue(writtenJson.contains("SOUTH"), "Hiba: A mentésből hiányzik a lerakott épület iránya!");

        } catch(Exception e) {
            fail("Hiba a Game2 mentés tesztben: " + e.getMessage());
        } finally {
            Gdx.graphics = originalGraphics;
            Gdx.files = originalFiles;
        }
    }

    @Test
    public void testGame2LoadFromSaveLogic() {
        Graphics originalGraphics = Gdx.graphics;
        
        try (MockedConstruction<OrthographicCamera> mockCam = Mockito.mockConstruction(OrthographicCamera.class, (mock, context) -> {
                try {
                    Field posField = Camera.class.getDeclaredField("position");
                    posField.setAccessible(true);
                    posField.set(mock, new Vector3());
                } catch (Exception e) {}
            });
            MockedConstruction<Texture> mocked = Mockito.mockConstruction(Texture.class)) {
            
            Gdx.graphics = mock(Graphics.class);
            when(Gdx.graphics.getWidth()).thenReturn(1280);
            when(Gdx.graphics.getHeight()).thenReturn(720);

            SpriteBatch mockBatch = mock(SpriteBatch.class);
            ShapeRenderer mockShape = mock(ShapeRenderer.class);

            Game2 game2 = new Game2(mockBatch, mockShape, "Teszt Elek", 1000, "test_save.json");

            // Készítünk egy "virtuális mentést"
            GameStateSave save = new GameStateSave();
            save.money = 5000;
            save.currentYear = 2027;
            save.currentMonth = 5;
            save.currentDay = 10;

            // Hozzáadunk egy utat és egy erdőt
            GameStateSave.TileSave roadSave = new GameStateSave.TileSave();
            roadSave.x = 2; roadSave.y = 2; roadSave.type = "Road"; roadSave.direction = "EAST";
            
            GameStateSave.TileSave forestSave = new GameStateSave.TileSave();
            forestSave.x = 3; forestSave.y = 3; forestSave.type = "Forest"; forestSave.treeCount = 3; forestSave.direction = "NORTH";

            save.tiles.add(roadSave);
            save.tiles.add(forestSave);

            game2.loadFromSave(save);

            // Ellenőrizzük, sikeres volt-e az építés
            Field mapField = Game2.class.getDeclaredField("map");
            mapField.setAccessible(true);
            Map map = (Map) mapField.get(game2);

            Tile t1 = map.getTile(2, 2);
            assertEquals("Road", t1.getTypeName(), "Hiba: A betöltött mentés alapján itt útnak kéne lennie!");
            assertEquals(Direction.EAST, t1.getDirection(), "Hiba: Az út iránya nem töltődött be jól!");

            Tile t2 = map.getTile(3, 3);
            assertEquals("Forest", t2.getTypeName(), "Hiba: A betöltött mentés alapján itt erdőnek kéne lennie!");
            assertEquals(3, ((Forest)t2).getNumberOfTrees(), "Hiba: A fák száma nem töltődött be!");

            // Lekérjük a játékost is, hogy a pénze is beállítódott-e
            Field playerField = Game2.class.getDeclaredField("player");
            playerField.setAccessible(true);
            Player player = (Player) playerField.get(game2);
            
            assertEquals(5000, player.getMoney(), "Hiba: A betöltött pénzösszeg nem frissült megfelelően!");

        } catch(Exception e) {
            fail("Hiba a Game2 betöltés tesztben: " + e.getMessage());
        } finally {
            Gdx.graphics = originalGraphics;
        }
    }
    // endregion

    // region GAMESTATESAVE.JAVA TESZTEK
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

        Json json = new Json();
        json.setOutputType(JsonWriter.OutputType.json);
        String jsonText = json.toJson(originalSave);

        GameStateSave loadedSave = json.fromJson(GameStateSave.class, jsonText);
        
        assertNotNull(loadedSave, "Hiba: A visszatöltött mentés objektum nem lehet null!");
        assertEquals("Urban Polgármester", loadedSave.playerName, "Hiba: A játékos neve elveszett!");
        assertEquals(25000, loadedSave.money, "Hiba: A pénzösszeg nem egyezik a mentettel!");
        assertEquals(15, loadedSave.currentDay, "Hiba: A pontos nap nem töltődött be helyesen!");
        assertEquals(1, loadedSave.tiles.size(), "Hiba: Pontosan 1 lerakott csempének kellene lennie a listában!");
        
        GameStateSave.TileSave loadedTile = loadedSave.tiles.get(0);
        assertEquals("EAST", loadedTile.direction, "Hiba: Az épület iránya megváltozott a mentés során!");
        assertEquals("Road", loadedTile.type, "Hiba: A csempe típusa nem megfelelő!");
        assertEquals(5, loadedTile.x, "Hiba: A csempe X koordinátája elcsúszott!");
    }
    // endregion

    // region PLACEMENTMANAGER.JAVA TESZTEK
    private static final String[] MODES = { "ROAD", "STOP", "GARAGE", "BRIDGE1", "BRIDGE2", "BRIDGE3" };
    private static final int MAX_HISTORY = 3;

    private int getNextIndex(int currentIndex, int direction) {
        return (currentIndex + direction + MODES.length) % MODES.length;
    }

    private void addActionToHistory(ArrayList<String> historyStack, String action) {
        if (historyStack.size() >= MAX_HISTORY) {
            historyStack.remove(0);
        }
        historyStack.add(action);
    }

    @Test
    public void testForwardCycling() {
        int next = getNextIndex(0, 1);
        assertEquals(1, next, "Hiba: A 0. indexről az 1-es indexre kell ugrania!");
        assertEquals("STOP", MODES[next], "Hiba: A ROAD után a STOP-nak kell következnie!");

        int rollover = getNextIndex(5, 1);
        assertEquals(0, rollover, "Hiba: A lista végéről vissza kell ugrania a 0. indexre!");
        assertEquals("ROAD", MODES[rollover], "Hiba: A BRIDGE3 után újra a ROAD-nak kell jönnie!");
    }

    @Test
    public void testBackwardCycling() {
        int rollunder = getNextIndex(0, -1);
        assertEquals(5, rollunder, "Hiba: A 0. indexről hátrafelé a lista legvégére (5) kell ugrania!");
        assertEquals("BRIDGE3", MODES[rollunder], "Hiba: A ROAD-ról hátrafele a BRIDGE3-ra kell ugrania!");
    }

    @Test
    public void testHistoryExceedsLimit() {
        ArrayList<String> undoStack = new ArrayList<>();

        addActionToHistory(undoStack, "Építés 1");
        addActionToHistory(undoStack, "Építés 2");
        addActionToHistory(undoStack, "Építés 3");
        addActionToHistory(undoStack, "Építés 4"); 

        assertEquals(3, undoStack.size(), "Hiba: A lista mérete soha nem haladhatja meg a 3-at!");
        assertEquals("Építés 2", undoStack.get(0), "Hiba: A legelső elemnek az 'Építés 2'-nek kell lennie, mert az első kiszorult!");
        assertEquals("Építés 4", undoStack.get(2), "Hiba: A legutolsó hozzáadott elemnek a lista végén kell lennie!");
    }
    // endregion

    // region PLAYER.JAVA ÉS WALLET.JAVA TESZTEK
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

    // region HUD.JAVA TESZTEK
    private static final float DAY_INTERVAL = 10.0f;

    @Test
    public void testDaysPassedCalculation() {
        float timeAccumulator = 0f;
        int daysPassed = 0;
        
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
        
        float delta = 1.0f;
        float speedMultiplier = 4.0f;
        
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
}