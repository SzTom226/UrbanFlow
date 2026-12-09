package io.github.some_example_name;

import com.badlogic.gdx.backends.headless.HeadlessApplication;
import com.badlogic.gdx.backends.headless.HeadlessApplicationConfiguration;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.EventListener;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.BitmapFont.BitmapFontData;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import org.mockito.MockedConstruction;

import java.nio.IntBuffer;

import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.*;
import com.badlogic.gdx.audio.*;
import java.util.Arrays;
import java.util.ArrayList;
import java.lang.reflect.Field;
import java.util.List;
import java.lang.reflect.Method;
import io.github.some_example_name.Offer.Offer;
import io.github.some_example_name.VehicleType.Vehicle;

/**
 * A grafikus felületek (UI) automatizált tesztelése Headless (képernyő nélküli) módban.
 */
public class GameUITest {
    
    // region SETUP & KONFIGURÁCIÓ
    /**
     * Ez a metódus minden teszt előtt egyszer fut le.
     * Felépíti a "Láthatatlan Játékmotort" a memóriában, és elhiteti vele,
     * hogy van grafikus kártyája, így a Texture és Skin betöltések nem omlanak össze.
     */
    @BeforeAll
    public static void setupHeadlessLibGDX() {
        HeadlessApplicationConfiguration config = new HeadlessApplicationConfiguration();
        new HeadlessApplication(new ApplicationAdapter() {}, config);
        
        // Mock-oljuk (szimuláljuk) az OpenGL környezetet a képek betöltéséhez
        GL20 gl = mock(GL20.class);
        Gdx.gl = gl;
        Gdx.gl20 = gl;

        // Szimuláljuk, hogy a grafikus kártya tud shadereket (id-kat) generálni
        when(gl.glCreateShader(anyInt())).thenReturn(1);
        when(gl.glCreateProgram()).thenReturn(1);

        // Ez fogja megoldani a "No buffer allocated!" hibát!
        when(gl.glGenBuffer()).thenReturn(1);
        when(gl.glGenTexture()).thenReturn(1);

        Answer<Void> shaderAnswer = new Answer<Void>() {
            @Override
            public Void answer(InvocationOnMock invocation) throws Throwable {
                int queryType = invocation.getArgument(1);
                IntBuffer buffer = invocation.getArgument(2);
                
                if (queryType == GL20.GL_COMPILE_STATUS || queryType == GL20.GL_LINK_STATUS) {
                    buffer.put(0, 1);
                } else {
                    buffer.put(0, 0);
                }
                return null;
            }
        };

        // Rákötjük ezt a logikát a LibGDX belső lekérdező függvényeire
        doAnswer(shaderAnswer).when(gl).glGetShaderiv(anyInt(), anyInt(), any(IntBuffer.class));
        doAnswer(shaderAnswer).when(gl).glGetProgramiv(anyInt(), anyInt(), any(IntBuffer.class));
    }
    // endregion

    // region MAIN MENU SCREEN TESZTEK
    @Test
    public void testMainMenuNavigation() {
        Main mockMainGame = mock(Main.class); // Csinálunk egy kamu Main osztályt
        MainMenuScreen mainMenu = new MainMenuScreen(mockMainGame);

        // Megkeressük az "ÚJ JÁTÉK" gombot és "rákattintunk"
        TextButton newGameBtn = findButtonByText(mainMenu, "ÚJ JÁTÉK");
        assertNotNull(newGameBtn, "Hiba: Nem található az 'ÚJ JÁTÉK' gomb a menüben!");
        simulateClick(newGameBtn);

        // Ellenőrizzük, hogy a gombnyomásra a játék meghívta-e a setScreen-t
        // egy NewGameScreen objektummal. (Így tudjuk, hogy sikeres volt a navigáció!)
        verify(mockMainGame, times(1)).setScreen(any(NewGameScreen.class));
    }

    @Test
    public void testMainMenuLoadGameButton() {
        Main mockMainGame = mock(Main.class);
        MainMenuScreen mainMenu = new MainMenuScreen(mockMainGame);

        TextButton loadBtn = findButtonByText(mainMenu, "BETÖLTÉS");
        assertNotNull(loadBtn, "Hiba: Nem található a 'BETÖLTÉS' gomb!");
        simulateClick(loadBtn);

        // Ellenőrizzük, hogy átvált-e a betöltés képernyőre
        verify(mockMainGame, times(1)).setScreen(any(LoadGameScreen.class));
    }

    @Test
    public void testMainMenuSettingsButton() {
        Main mockMainGame = mock(Main.class);
        MainMenuScreen mainMenu = new MainMenuScreen(mockMainGame);

        TextButton settingsBtn = findButtonByText(mainMenu, "BEÁLLÍTÁS");
        assertNotNull(settingsBtn, "Hiba: Nem található a 'BEÁLLÍTÁS' gomb!");
        simulateClick(settingsBtn);

        verify(mockMainGame, times(1)).setScreen(any(SettingsScreen.class));
    }

    @Test
    public void testMainMenuExitButton() {
        Main mockMainGame = mock(Main.class);
        MainMenuScreen mainMenu = new MainMenuScreen(mockMainGame);

        // 1. Lementjük az eredeti motort
        com.badlogic.gdx.Application originalApp = Gdx.app;
        
        try {
            // 2. Ideiglenesen lecseréljük a dublőrre
            Gdx.app = mock(com.badlogic.gdx.Application.class);

            TextButton exitBtn = findButtonByText(mainMenu, "KILÉPÉS");
            assertNotNull(exitBtn, "Hiba: Nem található a 'KILÉPÉS' gomb!");
            simulateClick(exitBtn);

            verify(Gdx.app, times(1)).exit();
        } finally {
            // 3. Bármi is történik, VISSZAÁLLÍTJUK az eredetit, hogy a többi teszt ne romoljon el!
            Gdx.app = originalApp;
        }
    }
    // endregion

    // region SETTINGS SCREEN TESZTEK
    @Test
    public void testSettingsScreenPreferencesSaving() {
        Main mockMainGame = mock(Main.class);
        SettingsScreen settingsScreen = new SettingsScreen(mockMainGame);
        Preferences prefs = Gdx.app.getPreferences("UrbanFlowSettings");

        // Töröljük a korábbi beállításokat a tiszta tesztért
        prefs.clear(); 
        prefs.flush();

        TextButton saveBtn = findButtonByText(settingsScreen, "MENTÉS");
        assertNotNull(saveBtn, "Hiba: Nem található a 'MENTÉS' gomb!");
        simulateClick(saveBtn);

        // Megnézzük, hogy a beállítások bekerültek-e a mentésbe
        assertTrue(prefs.contains("music_volume"), "Hiba: A hangerő nem mentődött el!");
        assertTrue(prefs.contains("fullscreen"), "Hiba: A fullscreen beállítás nem mentődött el!");
        assertTrue(prefs.contains("max_fps"), "Hiba: Az FPS limit nem mentődött el!");
    }

    @Test
    public void testSettingsScreenBackButton() {
        Main mockMainGame = mock(Main.class);
        SettingsScreen settingsScreen = new SettingsScreen(mockMainGame);

        TextButton backBtn = findButtonByText(settingsScreen, "KILÉPÉS");
        assertNotNull(backBtn, "Hiba: Nem található a 'KILÉPÉS' gomb!");
        simulateClick(backBtn);

        // Visszadobott-e minket a MainMenuScreen-re?
        verify(mockMainGame, times(1)).setScreen(any(MainMenuScreen.class));
    }

    @Test
    public void testSettingsScreenDefaultButton() {
        Main mockMainGame = mock(Main.class);
        SettingsScreen settingsScreen = new SettingsScreen(mockMainGame);
        Preferences prefs = Gdx.app.getPreferences("UrbanFlowSettings");

        // 1. Elrontjuk a beállításokat (nem alapértelmezett értékekre)
        prefs.putFloat("music_volume", 20f);
        prefs.putBoolean("fullscreen", true);
        prefs.putFloat("max_fps", 30f);
        prefs.flush();

        // 2. Rákattintunk az ALAPÉRTELMEZETT gombra
        TextButton defaultBtn = findButtonByText(settingsScreen, "ALAPÉRTELMEZETT");
        assertNotNull(defaultBtn, "Hiba: Nem található az 'ALAPÉRTELMEZETT' gomb!");
        simulateClick(defaultBtn);

        // 3. Rákattintunk a MENTÉS gombra, hogy érvényesítse a visszaállítást
        TextButton saveBtn = findButtonByText(settingsScreen, "MENTÉS");
        simulateClick(saveBtn);

        // 4. Ellenőrizzük, hogy a beállítások tényleg visszatértek-e az alap értékekre
        assertEquals(100f, prefs.getFloat("music_volume"), "Hiba: A hangerő nem állt vissza 100-ra!");
        assertFalse(prefs.getBoolean("fullscreen"), "Hiba: A fullscreen nem állt vissza hamisra!");
        assertEquals(60f, prefs.getFloat("max_fps"), "Hiba: Az FPS nem állt vissza 60-ra!");
    }
    // endregion

    // region NEW GAME SCREEN TESZTEK
    @Test
    public void testNewGameScreenBackButton() {
        Main mockMainGame = mock(Main.class);
        NewGameScreen newGameScreen = new NewGameScreen(mockMainGame);

        TextButton backBtn = findButtonByText(newGameScreen, "KILÉPÉS A FÖMENÜBE");
        assertNotNull(backBtn, "Hiba: Nem található a 'KILÉPÉS A FÖMENÜBE' gomb!");
        simulateClick(backBtn);

        verify(mockMainGame, times(1)).setScreen(any(MainMenuScreen.class));
    }

    @Test
    public void testNewGameScreenStartButton() {
        Main mockMainGame = mock(Main.class);
        mockMainGame.batch = mock(SpriteBatch.class);
        mockMainGame.shapeRenderer = mock(com.badlogic.gdx.graphics.glutils.ShapeRenderer.class);

        com.badlogic.gdx.Files originalFiles = Gdx.files;
        try {
            // Így az eredeti fájlkezelő betölti a képeket, de a mentést mi irányítjuk.
            Gdx.files = spy(originalFiles);
            com.badlogic.gdx.files.FileHandle mockFileHandle = mock(com.badlogic.gdx.files.FileHandle.class);
            
            // Csak a local() hívásokat térítjük el!
            doReturn(mockFileHandle).when(Gdx.files).local(anyString());
            when(mockFileHandle.exists()).thenReturn(false);

            NewGameScreen newGameScreen = new NewGameScreen(mockMainGame);

            TextButton startBtn = findButtonByText(newGameScreen, "ÚJ JÁTÉK INDÍTÁSA");
            assertNotNull(startBtn, "Hiba: Nem található az 'ÚJ JÁTÉK INDÍTÁSA' gomb!");
            simulateClick(startBtn);

            verify(mockMainGame, times(1)).setScreen(any(GameScreen.class));
        } finally {
            Gdx.files = originalFiles;
        }
    }

    @Test
    public void testNewGameScreenInputValidation() {
        Main mockMainGame = mock(Main.class);
        mockMainGame.batch = mock(SpriteBatch.class);
        mockMainGame.shapeRenderer = mock(com.badlogic.gdx.graphics.glutils.ShapeRenderer.class);

        com.badlogic.gdx.Files originalFiles = Gdx.files;
        try {
            // Spy használata itt is!
            Gdx.files = spy(originalFiles);
            com.badlogic.gdx.files.FileHandle mockFileHandle = mock(com.badlogic.gdx.files.FileHandle.class);
            
            doReturn(mockFileHandle).when(Gdx.files).local(anyString());
            when(mockFileHandle.exists()).thenReturn(false);

            NewGameScreen newGameScreen = new NewGameScreen(mockMainGame);

            // 1. Megkeressük a beviteli mezőket az alapértelmezett szövegük alapján
            TextField nameField = findTextFieldByText(newGameScreen, "Urban Flow Vállalat");
            TextField moneyField = findTextFieldByText(newGameScreen, "10000");
            
            assertNotNull(nameField, "Hiba: Nincs meg a név beviteli mező!");
            assertNotNull(moneyField, "Hiba: Nincs meg a pénz beviteli mező!");
            
            // 2. Hibás és üres adatok megadása a mezőkben
            nameField.setText("   ");
            moneyField.setText("-5000");

            TextButton startBtn = findButtonByText(newGameScreen, "ÚJ JÁTÉK INDÍTÁSA");
            simulateClick(startBtn);

            // A hibás adatok ellenére a kódodnak le kell tudnia kezelnie a hibát
            // és alapértelmezett értékekkel (Player 1 és 0 pénz) el kell indítania a játékot.
            verify(mockMainGame, times(1)).setScreen(any(GameScreen.class));
        } finally {
            Gdx.files = originalFiles;
        }
    }

    @Test
    public void testNewGameScreenEdgeCases() {
        Main mockMainGame = mock(Main.class);
        mockMainGame.batch = mock(SpriteBatch.class);
        mockMainGame.shapeRenderer = mock(com.badlogic.gdx.graphics.glutils.ShapeRenderer.class);

        com.badlogic.gdx.Files originalFiles = Gdx.files;
        try {
            Gdx.files = spy(originalFiles);
            com.badlogic.gdx.files.FileHandle mockFileHandle1 = mock(com.badlogic.gdx.files.FileHandle.class);
            com.badlogic.gdx.files.FileHandle mockFileHandle2 = mock(com.badlogic.gdx.files.FileHandle.class);
            
            // Szimuláljuk, hogy a "save_1.json" MÁR LÉTEZIK, de a "save_2.json" még szabad
            doReturn(mockFileHandle1).when(Gdx.files).local("saves/save_1.json");
            when(mockFileHandle1.exists()).thenReturn(true);

            doReturn(mockFileHandle2).when(Gdx.files).local("saves/save_2.json");
            when(mockFileHandle2.exists()).thenReturn(false);

            NewGameScreen newGameScreen = new NewGameScreen(mockMainGame);

            // Megkeressük a pénz beviteli mezőt
            TextField moneyField = findTextFieldByText(newGameScreen, "10000");
            assertNotNull(moneyField, "Hiba: Nincs meg a pénz beviteli mező!");
            
            // Betűket írunk be számok helyett
            moneyField.setText("betűketÍrokIde"); 

            TextButton startBtn = findButtonByText(newGameScreen, "ÚJ JÁTÉK INDÍTÁSA");
            simulateClick(startBtn);

            // Ha a játék nem omlott össze a betűk miatt, és sikeresen átlépett a GameScreen-re
            // (a háttérben megcsinálva a save_2.json-t), akkor a teszt sikeres!
            verify(mockMainGame, times(1)).setScreen(any(GameScreen.class));
        } finally {
            Gdx.files = originalFiles;
        }
    }
    // endregion

    // region LOAD GAME SCREEN TESZTEK
    @Test
    public void testLoadGameScreenEmptyState() {
        Main mockMainGame = mock(Main.class);
        
        com.badlogic.gdx.Files originalFiles = Gdx.files;
        try {
            Gdx.files = spy(originalFiles);
            com.badlogic.gdx.files.FileHandle mockFolder = mock(com.badlogic.gdx.files.FileHandle.class);
            
            // Szimuláljuk, hogy a mappa létezik, de teljesen üres
            doReturn(mockFolder).when(Gdx.files).local("saves");
            when(mockFolder.exists()).thenReturn(true);
            when(mockFolder.list(".json")).thenReturn(new com.badlogic.gdx.files.FileHandle[0]);

            LoadGameScreen loadGameScreen = new LoadGameScreen(mockMainGame);

            Label noSavesLabel = findLabelByText(loadGameScreen, "NINCSENEK MENTÉSEK");
            assertNotNull(noSavesLabel, "Hiba: Üres mappánál nem jelent meg a 'NINCSENEK MENTÉSEK' felirat!");
        } finally {
            Gdx.files = originalFiles;
        }
    }

    @Test
    public void testLoadGameScreenBackButtons() {
        Main mockMainGame = mock(Main.class);
        
        // Üres mappát adunk neki, hogy gyorsan lefusson
        com.badlogic.gdx.Files originalFiles = Gdx.files;
        try {
            Gdx.files = spy(originalFiles);
            com.badlogic.gdx.files.FileHandle mockFolder = mock(com.badlogic.gdx.files.FileHandle.class);
            doReturn(mockFolder).when(Gdx.files).local("saves");
            when(mockFolder.list(".json")).thenReturn(new com.badlogic.gdx.files.FileHandle[0]);

            LoadGameScreen loadGameScreen = new LoadGameScreen(mockMainGame);

            TextButton backBtn = findButtonByText(loadGameScreen, "KILÉPÉS A MENÜBE");
            assertNotNull(backBtn, "Hiba: Nincs meg a nagy kilépés gomb!");
            simulateClick(backBtn);
            verify(mockMainGame, times(1)).setScreen(any(MainMenuScreen.class));

            TextButton smallBackBtn = findButtonByText(loadGameScreen, "<-");
            assertNotNull(smallBackBtn, "Hiba: Nincs meg a fejlécben a kis 'back' gomb!");
            simulateClick(smallBackBtn);
            verify(mockMainGame, times(2)).setScreen(any(MainMenuScreen.class)); // Már kétszer hívtuk meg összesen
        } finally {
            Gdx.files = originalFiles;
        }
    }

    @Test
    public void testLoadGameScreenLoadSave() {
        Main mockMainGame = mock(Main.class);
        mockMainGame.batch = mock(SpriteBatch.class);
        mockMainGame.shapeRenderer = mock(com.badlogic.gdx.graphics.glutils.ShapeRenderer.class);

        com.badlogic.gdx.Files originalFiles = Gdx.files;
        try {
            Gdx.files = spy(originalFiles);
            
            // Szimuláljuk a "saves" mappát és benne egy fájlt
            com.badlogic.gdx.files.FileHandle mockFolder = mock(com.badlogic.gdx.files.FileHandle.class);
            com.badlogic.gdx.files.FileHandle mockSaveFile = mock(com.badlogic.gdx.files.FileHandle.class);
            
            doReturn(mockFolder).when(Gdx.files).local("saves");
            when(mockFolder.exists()).thenReturn(true);
            
            // Szimulált json tartalom
            GameStateSave fakeSave = new GameStateSave();
            fakeSave.playerName = "Test Player";
            fakeSave.money = 5000;
            String fakeJson = new Json().toJson(fakeSave);

            when(mockSaveFile.name()).thenReturn("save_1.json");
            when(mockSaveFile.readString()).thenReturn(fakeJson);
            when(mockSaveFile.lastModified()).thenReturn(System.currentTimeMillis());
            when(mockSaveFile.exists()).thenReturn(true);
            
            doReturn(mockSaveFile).when(Gdx.files).local("saves/save_1.json");

            // A lista lekérésekor a mi fájlunkat adja vissza
            when(mockFolder.list(".json")).thenReturn(new com.badlogic.gdx.files.FileHandle[]{ mockSaveFile });

            LoadGameScreen loadGameScreen = new LoadGameScreen(mockMainGame);

            // Megkeressük a generált "save_1.json" cimkét a listában (ez maga a slot), és rákattintunk
            Label saveLabel = findLabelByText(loadGameScreen, "SAVE_1");
            assertNotNull(saveLabel, "Hiba: Nem generálódott le a mentés gombja a UI-on!");
            
            // A kattintást a szülő Table-re (slot) kell küldenünk, mert arra van rákötve a ClickListener
            Table slotTable = (Table) saveLabel.getParent().getParent(); 
            simulateClick(slotTable);

            TextButton loadBtn = findButtonByText(loadGameScreen, "JÁTÉKÁLLÁS BETÖLTÉSE");
            simulateClick(loadBtn);

            verify(mockMainGame, times(1)).setScreen(any(GameScreen.class));

        } finally {
            Gdx.files = originalFiles;
        }
    }

    @Test
    public void testLoadGameScreenDeleteSave() {
        Main mockMainGame = mock(Main.class);

        com.badlogic.gdx.Files originalFiles = Gdx.files;
        try {
            Gdx.files = spy(originalFiles);
            
            com.badlogic.gdx.files.FileHandle mockFolder = mock(com.badlogic.gdx.files.FileHandle.class);
            com.badlogic.gdx.files.FileHandle mockSaveFile = mock(com.badlogic.gdx.files.FileHandle.class);
            
            doReturn(mockFolder).when(Gdx.files).local("saves");
            when(mockFolder.exists()).thenReturn(true);
            
            GameStateSave fakeSave = new GameStateSave();
            String fakeJson = new Json().toJson(fakeSave);

            when(mockSaveFile.name()).thenReturn("save_2.json");
            when(mockSaveFile.readString()).thenReturn(fakeJson);
            when(mockSaveFile.lastModified()).thenReturn(System.currentTimeMillis());
            
            doReturn(mockSaveFile).when(Gdx.files).local("saves/save_2.json");
            // A második frissítésnél (törlés után) már üres listát adunk vissza
            when(mockFolder.list(".json")).thenReturn(
                new com.badlogic.gdx.files.FileHandle[]{ mockSaveFile }, 
                new com.badlogic.gdx.files.FileHandle[0] 
            );

            LoadGameScreen loadGameScreen = new LoadGameScreen(mockMainGame);

            // Kiválasztjuk a slotot
            Label saveLabel = findLabelByText(loadGameScreen, "SAVE_2");
            Table slotTable = (Table) saveLabel.getParent().getParent(); 
            simulateClick(slotTable);

            TextButton deleteBtn = findButtonByText(loadGameScreen, "MENTÉS TÖRLÉSE");
            simulateClick(deleteBtn);

            verify(mockSaveFile, times(1)).delete();

            Label noSavesLabel = findLabelByText(loadGameScreen, "NINCSENEK MENTÉSEK");
            assertNotNull(noSavesLabel, "Hiba: Törlés után nem jelent meg az üres állapot felirata!");

        } finally {
            Gdx.files = originalFiles;
        }
    }

    @Test
    public void testLoadGameScreenEdgeCases() {
        Main mockMainGame = mock(Main.class);
        
        // Lementjük az eredeti appot és fájlkezelőt
        com.badlogic.gdx.Application originalApp = Gdx.app;
        com.badlogic.gdx.Files originalFiles = Gdx.files;
        
        try {
            // Lecseréljük az App-ot is, hogy le tudjuk hallgatni a hiba-logolást
            Gdx.app = mock(com.badlogic.gdx.Application.class);
            Gdx.files = spy(originalFiles);
            
            com.badlogic.gdx.files.FileHandle mockFolder = mock(com.badlogic.gdx.files.FileHandle.class);
            com.badlogic.gdx.files.FileHandle mockCorruptFile = mock(com.badlogic.gdx.files.FileHandle.class);
            
            // 1. EDGE CASE: A mappa NEM LÉTEZIK (kiváltja a saveFolder.mkdirs() hívást)
            doReturn(mockFolder).when(Gdx.files).local("saves");
            when(mockFolder.exists()).thenReturn(false); 
            
            // Szimulálunk egy olvashatatlan (sérült) JSON fájlt
            when(mockCorruptFile.name()).thenReturn("save_corrupt.json");
            when(mockCorruptFile.readString()).thenReturn("{ ez_egy_nagyon_hibas_json_file }");
            when(mockCorruptFile.lastModified()).thenReturn(System.currentTimeMillis());
            when(mockCorruptFile.exists()).thenReturn(true);
            
            doReturn(mockCorruptFile).when(Gdx.files).local("saves/save_corrupt.json");
            when(mockFolder.list(".json")).thenReturn(new com.badlogic.gdx.files.FileHandle[]{ mockCorruptFile });

            LoadGameScreen loadGameScreen = new LoadGameScreen(mockMainGame);

            verify(mockFolder, times(1)).mkdirs();

            // 2. EDGE CASE: Sérült fájl kezelése
            Label saveLabel = findLabelByText(loadGameScreen, "SAVE_CORRUPT");
            assertNull(saveLabel, "Hiba: A sérült mentés slotja megjelent, pedig át kellett volna ugrani!");
            
            // A logolásnak le kellett futnia a háttérben!
            verify(Gdx.app, times(1)).error(eq("LoadGame"), eq("Sérült mentés fájl átugrása: save_corrupt.json"));

            // Mivel az egyetlen létező fájl sérült volt, a listának üresnek kell maradnia
            Label noSavesLabel = findLabelByText(loadGameScreen, "NINCSENEK MENTÉSEK");
            assertNotNull(noSavesLabel, "Hiba: Sérült fájl átugrása után nem jelent meg az üres állapot felirata!");

        } finally {
            Gdx.app = originalApp;
            Gdx.files = originalFiles;
        }
    }
    // endregion

    // region HUD TESZTEK
    @Test
    public void testHudSaveButton() {
        Player mockPlayer = mock(Player.class);
        when(mockPlayer.getMoney()).thenReturn(5000);

        Runnable mockSave = mock(Runnable.class);
        
        Hud hud = new Hud(1280, 720, mockPlayer, null, null, null, null, null, null, mockSave);

        TextButton saveBtn = findButtonByText(hud, "MENTÉS");
        assertNotNull(saveBtn, "Hiba: A HUD-on nem található a MENTÉS gomb!");
        simulateClick(saveBtn);

        // Ellenőrizzük, hogy rákattintás után meghívta-e a mentés parancsot
        verify(mockSave, times(1)).run();
    }

    @Test
    public void testHudExitToMainMenuWithConfirmation() {
        Player mockPlayer = mock(Player.class);
        Runnable mockMainMenu = mock(Runnable.class);

        Hud hud = new Hud(1280, 720, mockPlayer, mockMainMenu, null, null, null, null, null, mock(Runnable.class));

        TextButton exitMenuBtn = findButtonByText(hud, "KILÉPÉS A FÖMENÜBE");
        simulateClick(exitMenuBtn);

        TextButton confirmExitBtn = findButtonByText(hud, "KILÉPÉS MENTÉS NÉLKÜL");
        assertNotNull(confirmExitBtn, "Hiba: Nem jelent meg a megerősítő ablak gombja!");
        simulateClick(confirmExitBtn);

        verify(mockMainMenu, times(1)).run();
    }

    @Test
    public void testHudPauseMenuWithEscapeKey() {
        Player mockPlayer = mock(Player.class);
        Runnable mockPause = mock(Runnable.class);
        Runnable mockResume = mock(Runnable.class);

        // Lementjük az eredeti bemenet-figyelőt
        com.badlogic.gdx.Input originalInput = Gdx.input;
        try {
            Gdx.input = mock(com.badlogic.gdx.Input.class);
            
            Hud hud = new Hud(1280, 720, mockPlayer, null, mockPause, mockResume, null, null, null, mock(Runnable.class));

            // Szimuláljuk, mintha a játékos pont most nyomta volna meg az ESC gombot!
            when(Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)).thenReturn(true);
            
            // Meghívjuk az act()-ot, mert a HUD ebben ellenőrzi a billentyűzetet
            hud.act(0.1f);

            verify(mockPause, times(1)).run();

            TextButton resumeBtn = findButtonByText(hud, "VISSZA A JÁTÉKBA");
            assertNotNull(resumeBtn, "Hiba: A szünet menü nem nyílt meg az ESC lenyomása után!");
            simulateClick(resumeBtn);

            verify(mockResume, times(1)).run();
        } finally {
            Gdx.input = originalInput;
        }
    }
    
    @Test
    public void testHudSettingsModal() {
        Player mockPlayer = mock(Player.class);
        Hud hud = new Hud(1280, 720, mockPlayer, null, null, null, null, null, null, mock(Runnable.class));

        TextButton settingsBtn = findButtonByText(hud, "BEÁLLÍTÁS");
        simulateClick(settingsBtn);

        TextButton defaultBtn = findButtonByText(hud, "ALAPÉRTELMEZETT");
        assertNotNull(defaultBtn, "Hiba: A beállítások ablak nem nyílt meg a HUD-on!");
        simulateClick(defaultBtn);

        TextButton closeBtn = findButtonByText(hud, "BEZÁRÁS");
        simulateClick(closeBtn);
    }

    @Test
    public void testHudSettingsSaveAndApply() {
        Player mockPlayer = mock(Player.class);
        Hud hud = new Hud(1280, 720, mockPlayer, null, null, null, null, null, null, mock(Runnable.class));

        com.badlogic.gdx.Graphics originalGraphics = Gdx.graphics;
        try {
            Gdx.graphics = mock(com.badlogic.gdx.Graphics.class);
            when(Gdx.graphics.getDisplayMode()).thenReturn(mock(com.badlogic.gdx.Graphics.DisplayMode.class));
            when(Gdx.graphics.getWidth()).thenReturn(1280); 

            TextButton settingsBtn = findButtonByText(hud, "BEÁLLÍTÁS");
            simulateClick(settingsBtn);

            // Mivel két "MENTÉS" gomb is van a képernyőn, megkeressük mindkettőt!
            java.util.List<TextButton> saveBtns = findAllButtonsByText(hud.getStage().getRoot(), "MENTÉS");
            
            // Az első (0. index) a játék mentése, a második (1. index) a beállítások mentése!
            assertTrue(saveBtns.size() >= 2, "Hiba: Nem találtam meg mindkét MENTÉS gombot!");
            simulateClick(saveBtns.get(1));

            verify(Gdx.graphics, times(1)).setWindowedMode(1280, 720);

        } finally {
            Gdx.graphics = originalGraphics;
        }
    }

    @Test
    public void testHudConfirmationDialogAlternativeButtons() {
        Player mockPlayer = mock(Player.class);
        Runnable mockMainMenu = mock(Runnable.class);
        Runnable mockSave = mock(Runnable.class);
        
        Hud hud = new Hud(1280, 720, mockPlayer, mockMainMenu, null, null, null, null, null, mockSave);

        TextButton mainMenuBtn = findButtonByText(hud, "KILÉPÉS A FÖMENÜBE");
        simulateClick(mainMenuBtn);

        TextButton cancelBtn = findButtonByText(hud, "MÉGSE");
        assertNotNull(cancelBtn, "Hiba: Nem található a MÉGSE gomb!");
        simulateClick(cancelBtn);
        
        verify(mockMainMenu, never()).run();

        simulateClick(mainMenuBtn);

        TextButton saveAndExitBtn = findButtonByText(hud, "MENTÉS ÉS KILÉPÉS");
        assertNotNull(saveAndExitBtn, "Hiba: Nem található a MENTÉS ÉS KILÉPÉS gomb!");
        simulateClick(saveAndExitBtn);

        verify(mockSave, times(1)).run();
        verify(mockMainMenu, times(1)).run();
    }

    @Test
    public void testHudTimeAdvancement() {
        Player mockPlayer = mock(Player.class);
        Hud hud = new Hud(1280, 720, mockPlayer, null, null, null, null, null, null, mock(Runnable.class));
        
        int startingDay = hud.getGameDay();

        // A HUD-ban DAY_INTERVAL = 10.0f (10 másodperc alatt telik el egy nap)
        // Szimuláljuk, hogy eltelik 11 másodperc a játékban (sebesség szorzó alapból 1x)
        hud.act(11.0f);

        assertNotEquals(startingDay, hud.getGameDay(), "Hiba: A játéknap nem lépett tovább az idő múlásával!");
    }

    @Test
    public void testGameOverScreenButtons() {
        Player mockPlayer = mock(Player.class);
        Runnable mockMainMenu = mock(Runnable.class);
        Runnable mockSave = mock(Runnable.class);
        
        Hud hud = new Hud(1280, 720, mockPlayer, mockMainMenu, null, null, null, null, null, mockSave);
        
        hud.showGameOver();
        
        TextButton saveAndExitBtn = findButtonByText(hud, "MENTÉS ÉS KILÉPÉS");
        assertNotNull(saveAndExitBtn, "Hiba: Nem található a MENTÉS ÉS KILÉPÉS gomb a Game Over képernyőn!");
        simulateClick(saveAndExitBtn);
        
        verify(mockSave, times(1)).run();
        verify(mockMainMenu, times(1)).run();
        
        Mockito.reset(mockSave, mockMainMenu);
        
        TextButton exitBtn = findButtonByText(hud, "KILÉPÉS MENTÉS NÉLKÜL");
        assertNotNull(exitBtn, "Hiba: Nem található a KILÉPÉS MENTÉS NÉLKÜL gomb a Game Over képernyőn!");
        simulateClick(exitBtn);
        
        verify(mockSave, never()).run();
        verify(mockMainMenu, times(1)).run();
    }

    @Test
    public void testHudGraphModalAndDataCollection() {
        Player mockPlayer = mock(Player.class);
        when(mockPlayer.getMoney()).thenReturn(10000);

        Hud hud = new Hud(1280, 720, mockPlayer, null, mock(Runnable.class), null, null, null, null, mock(Runnable.class));

        // Megnyitjuk a Grafikon ablakot
        try {
            Method showDevMethod = Hud.class.getDeclaredMethod("showDevelopmentModal", String.class);
            showDevMethod.setAccessible(true);
            showDevMethod.invoke(hud, "GRAFIKON");

            assertEquals(Hud.ActiveModel.DEVELOPMENT, hud.getActiveModel(), "Hiba: A grafikon ablak nem nyílt meg!");
            Label infoLabel = findLabelByText(hud, "Pénzstatisztika");
            assertNotNull(infoLabel, "Hiba: Hiányzik a 'Pénzstatisztika' felirat a grafikon ablakból!");

            TextButton backBtn = findButtonByText(hud, "VISSZA");
            assertNotNull(backBtn, "Hiba: Nem található a VISSZA gomb a grafikonon!");
            simulateClick(backBtn);

            for (int i = 0; i < 10; i++) {
                when(mockPlayer.getMoney()).thenReturn(10000 + (i * 1000));
                hud.act(10.0f);
            }

            showDevMethod.invoke(hud, "GRAFIKON");
            
            // Kinyerjük a belső history listákat, hogy lássuk, tényleg gyűjti-e az adatokat
            Field moneyHistoryField = Hud.class.getDeclaredField("moneyHistory");
            moneyHistoryField.setAccessible(true);
            List<Integer> history = (List<Integer>) moneyHistoryField.get(hud);

            assertTrue(history.size() > 1, "Hiba: A HUD nem gyűjti a pénzstatisztikát heti szinten az act() metódusban!");

        } catch (Exception e) {
            fail("Hiba a Grafikon UI tesztelés során: " + e.getMessage());
        }
    }

    @Test
    public void testHudNotesModalWithVehicles() {
        Player mockPlayer = mock(Player.class);
        
        // --- Szimulálunk egy üres flottát ---
        when(mockPlayer.getMyVehicles()).thenReturn(new ArrayList<>());
        Hud hud = new Hud(1280, 720, mockPlayer, null, mock(Runnable.class), null, null, null, null, mock(Runnable.class));

        try {
            Method showNotesMethod = Hud.class.getDeclaredMethod("showNotesModal");
            showNotesMethod.setAccessible(true);
            
            // Megnyitjuk a Járművek ablakot
            showNotesMethod.invoke(hud);
            assertEquals(Hud.ActiveModel.NOTES, hud.getActiveModel(), "Hiba: A Jegyzetek ablak nem nyílt meg!");
            
            assertNotNull(findLabelByText(hud, "Jelenleg nincs járműved."), "Hiba: Nem jelent meg az üres flotta üzenet!");

            simulateClick(findButtonByText(hud, "VISSZA"));

            // --- Szimulálunk egy flottát buszokkal és kamionokkal ---
            ArrayList<Vehicle> fleet = new ArrayList<>();
            
            io.github.some_example_name.VehicleType.Truck freeTruck = mock(io.github.some_example_name.VehicleType.Truck.class);
            when(freeTruck.getName()).thenReturn("Szabad IFA");
            when(freeTruck.getCategory()).thenReturn(io.github.some_example_name.VehicleType.VehicleCategory.TRUCK);
            when(freeTruck.getFulfillment()).thenReturn(100);
            when(freeTruck.hasAssignment()).thenReturn(false);
            
            io.github.some_example_name.VehicleType.Bus busyBus = mock(io.github.some_example_name.VehicleType.Bus.class);
            when(busyBus.getName()).thenReturn("Dolgozó Ikarus");
            when(busyBus.getCategory()).thenReturn(io.github.some_example_name.VehicleType.VehicleCategory.BUS);
            when(busyBus.getFulfillment()).thenReturn(80);
            when(busyBus.hasRouteAssignment()).thenReturn(true);
            io.github.some_example_name.Offer.RouteOffer mockRoute = mock(io.github.some_example_name.Offer.RouteOffer.class);
            when(mockRoute.getName()).thenReturn("3-as Járat");
            when(busyBus.getAssignedRoute()).thenReturn(mockRoute);

            fleet.add(freeTruck);
            fleet.add(busyBus);
            when(mockPlayer.getMyVehicles()).thenReturn(fleet);

            showNotesMethod.invoke(hud);

            assertNotNull(findLabelByText(hud, "Flottád összesen: 2 jármu"), "Hiba: A flotta számlálója hibás a Jegyzet ablakban!");

            assertNotNull(findLabelByText(hud, "Szabad IFA (TRUCK) - 100% - Szabad"), "Hiba: A szabad jármű sora nem jelent meg helyesen!");
            assertNotNull(findLabelByText(hud, "Dolgozó Ikarus (BUS) - 80% - Foglalt: 3-as Járat"), "Hiba: A foglalt busz sora nem jelent meg helyesen!");

        } catch (Exception e) {
            fail("Hiba a Jármű jegyzet UI tesztelés során: " + e.getMessage());
        }
    }

    @Test
    public void testHudTimeAccumulationAndSnapshots() {
        Player mockPlayer = mock(Player.class);
        Hud hud = new Hud(1280, 720, mockPlayer, null, mock(Runnable.class), null, null, null, null, mock(Runnable.class));
        
        int startDay = hud.getGameDay();
        
        try {
            Method setPausedMethod = Hud.class.getDeclaredMethod("setPaused", boolean.class);
            setPausedMethod.setAccessible(true);
            setPausedMethod.invoke(hud, true);
        } catch (Exception e) {}
        
        hud.act(10.0f);
        assertEquals(startDay, hud.getGameDay(), "Hiba: Szüneteltetett (paused) állapotban is telt a HUD belső ideje!");
        
        try {
            Method setPausedMethod = Hud.class.getDeclaredMethod("setPaused", boolean.class);
            setPausedMethod.setAccessible(true);
            setPausedMethod.invoke(hud, false);
            
            Method showModalMethod = Hud.class.getDeclaredMethod("showModal", String.class, Hud.ActiveModel.class);
            showModalMethod.setAccessible(true);
            showModalMethod.invoke(hud, "BEÁLLÍTÁSOK", Hud.ActiveModel.SETTINGS);
        } catch (Exception e) {}

        hud.act(10.0f);
        assertEquals(startDay, hud.getGameDay(), "Hiba: Nyitott Modal ablak (pl. Beállítások) alatt is telt a HUD belső ideje!");
    }
    // endregion

    // region GARAGE SCREEN TESZTEK
    @Test
    public void testGarageScreenEmptyStateAndClose() {
        Player mockPlayer = mock(Player.class);
        when(mockPlayer.getMoney()).thenReturn(1000); // Kevés pénz
        when(mockPlayer.getMyVehicles()).thenReturn(new java.util.ArrayList<>()); // Üres flotta
        
        Runnable mockClose = mock(Runnable.class);

        Skin skin = createMockSkin();
        
        GarageScreen garage = new GarageScreen(skin, mockPlayer, mockClose);
        garage.show();

        Label emptyLabel = findLabelByText(garage, "A garázsod jelenleg üres.");
        assertNotNull(emptyLabel, "Hiba: Az üres garázs felirat nem jelent meg!");

        // Szimuláljuk az ESC gomb lenyomását a bezáráshoz
        com.badlogic.gdx.Input originalInput = Gdx.input;
        try {
            Gdx.input = mock(com.badlogic.gdx.Input.class);
            when(Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)).thenReturn(true);
            
            garage.update();

            // Ellenőrizzük, hogy meghívódott-e a bezárás callback
            verify(mockClose, times(1)).run();
            assertFalse(garage.isVisible(), "Hiba: A garázs nem tűnt el az ESC megnyomása után!");
        } finally {
            Gdx.input = originalInput;
        }
    }

    @Test
    public void testGarageScreenBuyingVehicles() {
        Player mockPlayer = mock(Player.class);
        Wallet mockWallet = mock(Wallet.class); 
        
        when(mockPlayer.getMoney()).thenReturn(20000); 
        when(mockPlayer.getWallet()).thenReturn(mockWallet);
        when(mockPlayer.getMyVehicles()).thenReturn(new java.util.ArrayList<>());
        
        Skin skin = createMockSkin();
        
        GarageScreen garage = new GarageScreen(skin, mockPlayer, mock(Runnable.class));
        garage.show();

        try {
            java.lang.reflect.Field stageField = garage.getClass().getDeclaredField("stage");
            stageField.setAccessible(true);
            Stage stage = (Stage) stageField.get(garage);
            
            java.util.List<TextButton> buyButtons = findAllButtonsByText(stage.getRoot(), "Vásárlás");
            assertTrue(buyButtons.size() >= 2, "Hiba: Nem találtam meg a bolti Vásárlás gombokat!");

            // Busz vásárlása
            simulateClick(buyButtons.get(0));
            verify(mockWallet, times(1)).spendMoney(5000);
            verify(mockPlayer, times(1)).addVehicle(any(io.github.some_example_name.VehicleType.Bus.class));

            // Kamion vásárlása
            simulateClick(buyButtons.get(1));
            verify(mockWallet, times(1)).spendMoney(7500);
            verify(mockPlayer, times(1)).addVehicle(any(io.github.some_example_name.VehicleType.Truck.class));

        } catch (Exception e) {
            fail("Reflection hiba a Garázs tesztben: " + e.getMessage());
        }
    }

    @Test
    public void testGarageScreenFlotaManagement() {
        Player mockPlayer = mock(Player.class);
        Wallet mockWallet = mock(Wallet.class);
        when(mockPlayer.getMoney()).thenReturn(10000); 
        when(mockPlayer.getWallet()).thenReturn(mockWallet);

        // Csinálunk egy buszt, ami kicsit sérült
        io.github.some_example_name.VehicleType.Bus mockBus = mock(io.github.some_example_name.VehicleType.Bus.class);
        when(mockBus.getName()).thenReturn("Teszt Busz");
        when(mockBus.getFulfillment()).thenReturn(50); 
        
        when(mockBus.getRepairPrice()).thenReturn(1000);
        when(mockBus.getBuyPrice()).thenReturn(5000);

        // A játékos flottájába betesszük ezt a buszt
        java.util.ArrayList<io.github.some_example_name.VehicleType.Vehicle> fleet = new java.util.ArrayList<>();
        fleet.add(mockBus);
        when(mockPlayer.getMyVehicles()).thenReturn(fleet);

        Skin skin = createMockSkin();
        
        GarageScreen garage = new GarageScreen(skin, mockPlayer, mock(Runnable.class));
        garage.show();

        try {
            java.lang.reflect.Field stageField = garage.getClass().getDeclaredField("stage");
            stageField.setAccessible(true);
            Stage stage = (Stage) stageField.get(garage);
            
            // Javítás Teszt
            TextButton repairBtn = findAllButtonsByText(stage.getRoot(), "Javítás (1000$)").get(0);
            assertNotNull(repairBtn, "Hiba: A javítás gomb nem generálódott le!");
            simulateClick(repairBtn);
            
            verify(mockWallet, times(1)).spendMoney(1000);
            verify(mockBus, times(1)).repair();

            // Eladás Teszt
            TextButton sellBtn = findAllButtonsByText(stage.getRoot(), "Eladás (3500$)").get(0);
            assertNotNull(sellBtn, "Hiba: Az eladás gomb nem generálódott le a helyes árral!");
            simulateClick(sellBtn);

            verify(mockWallet, times(1)).addIncome(3500);
            
            assertTrue(fleet.isEmpty(), "Hiba: A jármű nem törlődött a flottából az eladás után!");

        } catch (Exception e) {
            fail("Reflection hiba a Garázs tesztben: " + e.getMessage());
        }
    }

    @Test
    public void testGarageScreenNegativeCases() {
        Player mockPlayer = mock(Player.class);
        Wallet mockWallet = mock(Wallet.class);

        // Csóró játékos szimulálása
        when(mockPlayer.getMoney()).thenReturn(0);
        when(mockPlayer.getWallet()).thenReturn(mockWallet);

        // Tökéletes állapotú busz szimulálása
        io.github.some_example_name.VehicleType.Bus mockBus = mock(io.github.some_example_name.VehicleType.Bus.class);
        when(mockBus.getName()).thenReturn("Tökéletes Busz");
        when(mockBus.getFulfillment()).thenReturn(100); // Hibátlan!
        when(mockBus.getRepairPrice()).thenReturn(1000);
        when(mockBus.getBuyPrice()).thenReturn(5000);

        java.util.ArrayList<io.github.some_example_name.VehicleType.Vehicle> fleet = new java.util.ArrayList<>();
        fleet.add(mockBus);
        when(mockPlayer.getMyVehicles()).thenReturn(fleet);

        Skin skin = createMockSkin();
        GarageScreen garage = new GarageScreen(skin, mockPlayer, mock(Runnable.class));
        garage.show();

        try {
            java.lang.reflect.Field stageField = garage.getClass().getDeclaredField("stage");
            stageField.setAccessible(true);
            Stage stage = (Stage) stageField.get(garage);

            // Vásárlás pénz nélkül
            java.util.List<TextButton> buyButtons = findAllButtonsByText(stage.getRoot(), "Vásárlás");
            simulateClick(buyButtons.get(0)); // Rákattintunk a busz vásárlásra
            
            verify(mockWallet, never()).spendMoney(anyInt());
            verify(mockPlayer, never()).addVehicle(any());

            // Tökéletes jármű javítása
            TextButton repairBtn = findAllButtonsByText(stage.getRoot(), "Javítás (1000$)").get(0);
            
            // A gombnak tényleg le kellett tiltódnia
            assertTrue(repairBtn.isDisabled(), "Hiba: A 100%-os busz javítás gombja nincs letiltva!");
            
            // Ha a játékos valahogy "kikényszerít" egy kattintást, akkor sem szabad javítania a if védelem miatt!
            simulateClick(repairBtn);
            verify(mockBus, never()).repair();

        } catch (Exception e) {
            fail("Reflection hiba a Garázs negatív tesztben: " + e.getMessage());
        }
    }
    // endregion

    // region STOP SCREEN TESZTEK
    @Test
    public void testStopScreenEmptyStateAndClose() {
        Player mockPlayer = mock(Player.class);
        Map mockMap = mock(Map.class);
        Stop mockStop = mock(Stop.class);
        Runnable mockClose = mock(Runnable.class);

        // A Map nem ad vissza megállókat, így nem lesznek ajánlatok
        when(mockMap.getStops()).thenReturn(new ArrayList<>());

        Skin skin = createMockSkin();
        StopScreen stopScreen = new StopScreen(skin, mockPlayer, mockStop, mockMap, mockClose);
        stopScreen.show();

        Label noOffersLabel = findLabelByText(stopScreen, "Nincsenek munkák.");
        assertNotNull(noOffersLabel, "Hiba: Nem jelent meg a 'Nincsenek munkák.' felirat!");

        // Bezárás gomb tesztelése
        TextButton closeBtn = findButtonByText(stopScreen, "Bezár");
        assertNotNull(closeBtn, "Hiba: Nem található a Bezár gomb!");
        simulateClick(closeBtn);

        verify(mockClose, times(1)).run();
        assertFalse(stopScreen.isVisible(), "Hiba: A képernyő nem tűnt el a bezárás után!");
    }

    @Test
    public void testStopScreenOfferNavigation() {
        Player mockPlayer = mock(Player.class);
        Map mockMap = mock(Map.class);
        Stop mockStop = mock(Stop.class);

        Tile t1 = mock(Tile.class); Tile t2 = mock(Tile.class); Tile t3 = mock(Tile.class);
        when(mockMap.getStops()).thenReturn(new ArrayList<>(Arrays.asList(t1, t2, t3)));
        
        // Érvényes útvonal, hogy a gombok ne legyenek letiltva
        ArrayList<Vector2> validRoute = new ArrayList<>();
        validRoute.add(new Vector2(10, 10));
        validRoute.add(new Vector2(20, 20));
        when(mockMap.buildRouteThroughStops(any(), any(), any(), any())).thenReturn(validRoute);
        when(mockMap.buildRouteThroughStops(any(), any(), any())).thenReturn(validRoute);

        Skin skin = createMockSkin();
        StopScreen stopScreen = new StopScreen(skin, mockPlayer, mockStop, mockMap, mock(Runnable.class));
        stopScreen.show();

        try {
            java.lang.reflect.Field stageField = stopScreen.getClass().getDeclaredField("stage");
            stageField.setAccessible(true);
            Stage stage = (Stage) stageField.get(stopScreen);

            java.util.List<TextButton> selectButtons = findAllButtonsByText(stage.getRoot(), "Kiválaszt");
            assertFalse(selectButtons.isEmpty(), "Hiba: Nem generálódtak le az ajánlatok!");
            assertFalse(selectButtons.get(0).isDisabled(), "Hiba: Az érvényes útvonalú ajánlat gombja le van tiltva!");
            simulateClick(selectButtons.get(0));

            TextButton backBtn = findButtonByText(stopScreen, "Vissza");
            assertNotNull(backBtn, "Hiba: Nem jelent meg a Vissza gomb a munka kiválasztása után!");

            simulateClick(backBtn);

            selectButtons = findAllButtonsByText(stage.getRoot(), "Kiválaszt");
            assertFalse(selectButtons.isEmpty(), "Hiba: Visszalépés után nem jelentek meg újra a munkák!");

        } catch (Exception e) {
            fail("Reflection hiba a StopScreen navigációs tesztben: " + e.getMessage());
        }
    }

    @Test
    public void testStopScreenBusAssignmentLogic() {
        Player mockPlayer = mock(Player.class);
        Map mockMap = mock(Map.class);
        Stop mockStop = mock(Stop.class);

        Tile t1 = mock(Tile.class); Tile t2 = mock(Tile.class); Tile t3 = mock(Tile.class);
        when(mockMap.getStops()).thenReturn(new ArrayList<>(Arrays.asList(t1, t2, t3)));
        
        // Érvényes útvonal
        ArrayList<Vector2> validRoute = new ArrayList<>();
        validRoute.add(new Vector2(10, 10));
        validRoute.add(new Vector2(20, 20));
        when(mockMap.buildRouteThroughStops(any(), any(), any(), any())).thenReturn(validRoute);
        when(mockMap.buildRouteThroughStops(any(), any(), any())).thenReturn(validRoute);

        io.github.some_example_name.VehicleType.Bus perfectBus = mock(io.github.some_example_name.VehicleType.Bus.class);
        when(perfectBus.getName()).thenReturn("Tökéletes Busz");
        when(perfectBus.getFulfillment()).thenReturn(100);
        when(perfectBus.hasRouteAssignment()).thenReturn(false);

        io.github.some_example_name.VehicleType.Bus brokenBus = mock(io.github.some_example_name.VehicleType.Bus.class);
        when(brokenBus.getName()).thenReturn("Rossz Busz");
        when(brokenBus.getFulfillment()).thenReturn(30);
        when(brokenBus.hasRouteAssignment()).thenReturn(false);

        io.github.some_example_name.VehicleType.Bus workingBus = mock(io.github.some_example_name.VehicleType.Bus.class);
        when(workingBus.getName()).thenReturn("Dolgozó Busz");
        when(workingBus.getFulfillment()).thenReturn(100);
        when(workingBus.hasRouteAssignment()).thenReturn(true);

        when(mockPlayer.getMyVehicles()).thenReturn(new ArrayList<>(Arrays.asList(perfectBus, brokenBus, workingBus)));

        Skin skin = createMockSkin();
        StopScreen stopScreen = new StopScreen(skin, mockPlayer, mockStop, mockMap, mock(Runnable.class));
        stopScreen.show();

        try {
            java.lang.reflect.Field stageField = stopScreen.getClass().getDeclaredField("stage");
            stageField.setAccessible(true);
            Stage stage = (Stage) stageField.get(stopScreen);

            java.util.List<TextButton> selectButtons = findAllButtonsByText(stage.getRoot(), "Kiválaszt");
            assertFalse(selectButtons.get(0).isDisabled(), "Hiba: Az érvényes ajánlat gombja le van tiltva!");
            simulateClick(selectButtons.get(0));

            java.util.List<TextButton> assignButtons = findAllButtonsByText(stage.getRoot(), "Hozzárendel");
            assertEquals(3, assignButtons.size(), "Hiba: Nem jelent meg mind a 3 buszhoz a gomb!");

            assertFalse(assignButtons.get(0).isDisabled(), "Hiba: A tökéletes busz gombja le van tiltva!");
            assertTrue(assignButtons.get(1).isDisabled(), "Hiba: A sérült busz gombja nincs letiltva!");
            assertTrue(assignButtons.get(2).isDisabled(), "Hiba: A már dolgozó busz gombja nincs letiltva!");

            simulateClick(assignButtons.get(0));

            verify(perfectBus, times(1)).assignRoute(any(io.github.some_example_name.Offer.RouteOffer.class));

        } catch (Exception e) {
            fail("Reflection hiba a StopScreen hozzárendelés tesztben: " + e.getMessage());
        }
    }

    @Test
    public void testStopScreenNoBusesAndEscape() {
        Player mockPlayer = mock(Player.class);
        Map mockMap = mock(Map.class);
        Stop mockStop = mock(Stop.class);
        Runnable mockClose = mock(Runnable.class);

        Tile t1 = mock(Tile.class); Tile t2 = mock(Tile.class); Tile t3 = mock(Tile.class);
        when(mockMap.getStops()).thenReturn(new ArrayList<>(Arrays.asList(t1, t2, t3)));
        
        // Érvényes útvonal
        ArrayList<Vector2> validRoute = new ArrayList<>();
        validRoute.add(new Vector2(10, 10));
        validRoute.add(new Vector2(20, 20));
        when(mockMap.buildRouteThroughStops(any(), any(), any(), any())).thenReturn(validRoute);
        when(mockMap.buildRouteThroughStops(any(), any(), any())).thenReturn(validRoute);

        when(mockPlayer.getMyVehicles()).thenReturn(new ArrayList<>());

        Skin skin = createMockSkin();
        StopScreen stopScreen = new StopScreen(skin, mockPlayer, mockStop, mockMap, mockClose);
        stopScreen.show();

        try {
            java.lang.reflect.Field stageField = stopScreen.getClass().getDeclaredField("stage");
            stageField.setAccessible(true);
            Stage stage = (Stage) stageField.get(stopScreen);

            java.util.List<TextButton> selectButtons = findAllButtonsByText(stage.getRoot(), "Kiválaszt");
            assertFalse(selectButtons.get(0).isDisabled(), "Hiba: Az érvényes ajánlat gombja le van tiltva!");
            simulateClick(selectButtons.get(0));

            Label noBusLabel = findLabelByText(stopScreen, "Nincsenek buszok a flottában!");
            assertNotNull(noBusLabel, "Hiba: Nem jelent meg a 'Nincsenek buszok...' felirat üres flotta esetén!");

            com.badlogic.gdx.Input originalInput = Gdx.input;
            try {
                Gdx.input = mock(com.badlogic.gdx.Input.class);
                when(Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)).thenReturn(true);

                stopScreen.update();

                verify(mockClose, times(1)).run();
                assertFalse(stopScreen.isVisible(), "Hiba: A képernyő nem tűnt el az ESC megnyomása után!");
            } finally {
                Gdx.input = originalInput;
            }

        } catch (Exception e) {
            fail("Reflection hiba a StopScreen negatív tesztben: " + e.getMessage());
        }
    }

    // endregion

    // region GAME SCREEN TESZTEK
    @Test
    public void testGameScreenRenderNormalExecution() {
        Main mockMainGame = mock(Main.class);
        Game2 mockGame2 = mock(Game2.class);
        
        // Szimuláljuk, hogy a játékos NEM akar kilépni
        when(mockGame2.consumeMainMenuRequest()).thenReturn(false);

        GameScreen gameScreen = new GameScreen(mockMainGame, mockGame2);
        
        // Meghívjuk a rajzoló ciklust
        gameScreen.render(0.1f);

        verify(mockGame2, times(1)).act(0.1f);
        verify(mockGame2, times(1)).render();
        
        verify(mockMainGame, never()).setScreen(any());
    }

    @Test
    public void testGameScreenRenderMainMenuRequest() {
        Main mockMainGame = mock(Main.class);
        Game2 mockGame2 = mock(Game2.class);
        
        // Szimuláljuk, hogy a HUD-on keresztül a játékos KILÉPÉST kért
        when(mockGame2.consumeMainMenuRequest()).thenReturn(true);

        GameScreen gameScreen = new GameScreen(mockMainGame, mockGame2);
        gameScreen.render(0.1f);

        verify(mockGame2, times(1)).act(0.1f);
        verify(mockGame2, never()).render();
        
        // A memóriát fel kellett szabadítania és képernyőt kellett váltania
        verify(mockGame2, times(1)).dispose();
        verify(mockMainGame, times(1)).setScreen(any(MainMenuScreen.class));
    }

    @Test
    public void testGameScreenResizeAndDispose() {
        Main mockMainGame = mock(Main.class);
        Game2 mockGame2 = mock(Game2.class);

        GameScreen gameScreen = new GameScreen(mockMainGame, mockGame2);
        
        // Átméretezés tesztelése
        gameScreen.resize(1920, 1080);
        verify(mockGame2, times(1)).resize(1920, 1080);

        // Memória felszabadítás (Dispose) tesztelése
        gameScreen.dispose();
        verify(mockGame2, times(1)).dispose();
        
        gameScreen.dispose();
        verify(mockGame2, times(1)).dispose();
    }
    // endregion

    // region GAME2.JAVA TESZTEK
    @Test
    public void testGame2StateManagement() {
        Graphics originalGraphics = Gdx.graphics;
        
        try (
            MockedConstruction<OrthographicCamera> mockCam = Mockito.mockConstruction(OrthographicCamera.class, (mock, context) -> {
                try {
                    Field posField = Camera.class.getDeclaredField("position");
                    posField.setAccessible(true);
                    posField.set(mock, new Vector3());
                } catch (Exception e) {}
            });
            MockedConstruction<Texture> mockedTex = Mockito.mockConstruction(Texture.class);
            MockedConstruction<Hud> mockHud = Mockito.mockConstruction(Hud.class, (mock, context) -> {
                Stage mockStage = mock(Stage.class);
                when(mock.getStage()).thenReturn(mockStage);
            });
            MockedConstruction<GarageScreen> mockGarage = Mockito.mockConstruction(GarageScreen.class)
        ) {
            Gdx.graphics = mock(Graphics.class);
            when(Gdx.graphics.getWidth()).thenReturn(1280);
            when(Gdx.graphics.getHeight()).thenReturn(720);

            SpriteBatch mockBatch = mock(SpriteBatch.class);
            ShapeRenderer mockShape = mock(ShapeRenderer.class);

            Game2 game2 = new Game2(mockBatch, mockShape, "Teszt Elek", 1000, "test_save.json");

            // Főmenü kérés tesztelése
            assertFalse(game2.consumeMainMenuRequest(), "Hiba: Kezdetben nem szabadna főmenü kérésnek lennie!");
            
            Method requestMenuMethod = Game2.class.getDeclaredMethod("requestMainMenu");
            requestMenuMethod.setAccessible(true);
            requestMenuMethod.invoke(game2);

            assertTrue(game2.consumeMainMenuRequest(), "Hiba: A kérés után a consume-nak true-t kell adnia!");
            assertFalse(game2.consumeMainMenuRequest(), "Hiba: A második consume-nak már false-nak kell lennie!");

            // Pause / Resume tesztelése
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
        
        try (
            MockedConstruction<OrthographicCamera> mockCam = Mockito.mockConstruction(OrthographicCamera.class, (mock, context) -> {
                try {
                    Field posField = Camera.class.getDeclaredField("position");
                    posField.setAccessible(true);
                    posField.set(mock, new Vector3());
                } catch (Exception e) {}
            });
            MockedConstruction<Texture> mockedTex = Mockito.mockConstruction(Texture.class);
            MockedConstruction<Hud> mockHud = Mockito.mockConstruction(Hud.class, (mock, context) -> {
                Stage mockStage = mock(Stage.class);
                when(mock.getStage()).thenReturn(mockStage);
            });
            MockedConstruction<GarageScreen> mockGarage = Mockito.mockConstruction(GarageScreen.class)
        ) {
            Gdx.graphics = mock(Graphics.class);
            when(Gdx.graphics.getWidth()).thenReturn(1280);
            when(Gdx.graphics.getHeight()).thenReturn(720);

            Gdx.files = spy(originalFiles);
            FileHandle mockFolder = mock(FileHandle.class);
            FileHandle mockFile = mock(FileHandle.class);
            
            doReturn(mockFolder).when(Gdx.files).local("saves");
            doReturn(mockFile).when(Gdx.files).local("saves/test_save.json");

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
        
        try (
            MockedConstruction<OrthographicCamera> mockCam = Mockito.mockConstruction(OrthographicCamera.class, (mock, context) -> {
                try {
                    Field posField = Camera.class.getDeclaredField("position");
                    posField.setAccessible(true);
                    posField.set(mock, new Vector3());
                } catch (Exception e) {}
            });
            MockedConstruction<Texture> mockedTex = Mockito.mockConstruction(Texture.class);
            MockedConstruction<Hud> mockHud = Mockito.mockConstruction(Hud.class, (mock, context) -> {
                Stage mockStage = Mockito.mock(Stage.class);
                Mockito.when(mock.getStage()).thenReturn(mockStage);
            });
            MockedConstruction<GarageScreen> mockGarage = Mockito.mockConstruction(GarageScreen.class)
        ) {
            Gdx.graphics = Mockito.mock(Graphics.class);
            Mockito.when(Gdx.graphics.getWidth()).thenReturn(1280);
            Mockito.when(Gdx.graphics.getHeight()).thenReturn(720);

            SpriteBatch mockBatch = Mockito.mock(SpriteBatch.class);
            ShapeRenderer mockShape = Mockito.mock(ShapeRenderer.class);

            Game2 game2 = new Game2(mockBatch, mockShape, "Teszt Elek", 1000, "test_save.json");

            // Készítünk egy "virtuális mentést"
            GameStateSave save = new GameStateSave();
            save.money = 5000;
            save.currentYear = 2027;
            save.currentMonth = 5;
            save.currentDay = 10;

            // Útszakasz
            GameStateSave.TileSave roadSave1 = new GameStateSave.TileSave();
            roadSave1.x = 2; roadSave1.y = 2; roadSave1.type = "Road"; roadSave1.direction = "EAST";
            
            GameStateSave.TileSave roadSave2 = new GameStateSave.TileSave();
            roadSave2.x = 3; roadSave2.y = 2; roadSave2.type = "Road"; roadSave2.direction = "EAST";
            
            GameStateSave.TileSave forestSave = new GameStateSave.TileSave();
            forestSave.x = 4; forestSave.y = 4; forestSave.type = "Forest"; forestSave.treeCount = 3; forestSave.direction = "NORTH";

            save.tiles.add(roadSave1);
            save.tiles.add(roadSave2);
            save.tiles.add(forestSave);

            game2.loadFromSave(save);

            Field mapField = Game2.class.getDeclaredField("map");
            mapField.setAccessible(true);
            Map map = (Map) mapField.get(game2);

            Tile t1 = map.getTile(2, 2);
            assertEquals("Road", t1.getTypeName(), "Hiba: A betöltött mentés alapján itt útnak kéne lennie!");
            
            assertEquals(Direction.EAST, t1.getDirection(), "Hiba: Az út iránya nem töltődött be jól!");

            Tile t2 = map.getTile(4, 4);
            assertEquals("Forest", t2.getTypeName(), "Hiba: A betöltött mentés alapján itt erdőnek kéne lennie!");
            assertEquals(3, ((Forest)t2).getNumberOfTrees(), "Hiba: A fák száma nem töltődött be!");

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

    @Test
    public void testVehicleLoadingFromSave() {
        Graphics originalGraphics = Gdx.graphics;
        try (
            MockedConstruction<OrthographicCamera> mockCam = Mockito.mockConstruction(OrthographicCamera.class, (mock, context) -> {
                try {
                    Field posField = Camera.class.getDeclaredField("position");
                    posField.setAccessible(true);
                    posField.set(mock, new Vector3());
                } catch (Exception e) {}
            });
            MockedConstruction<Texture> mockedTex = Mockito.mockConstruction(Texture.class);
            MockedConstruction<Hud> mockHud = Mockito.mockConstruction(Hud.class, (mock, context) -> {
                Stage mockStage = Mockito.mock(Stage.class);
                Mockito.when(mock.getStage()).thenReturn(mockStage);
            });
            MockedConstruction<GarageScreen> mockGarage = Mockito.mockConstruction(GarageScreen.class)
        ) {
            Gdx.graphics = Mockito.mock(Graphics.class);
            Mockito.when(Gdx.graphics.getWidth()).thenReturn(1280);
            Mockito.when(Gdx.graphics.getHeight()).thenReturn(720);

            SpriteBatch mockBatch = Mockito.mock(SpriteBatch.class);
            ShapeRenderer mockShape = Mockito.mock(ShapeRenderer.class);

            Game2 game2 = new Game2(mockBatch, mockShape, "Flotta Menedzser", 1000, "test_save.json");

            // Készítünk egy "virtuális mentést", benne két járművel ÉS útvonalakkal
            GameStateSave save = new GameStateSave();
            save.money = 5000;
            
            // --- BUSZ MENTÉS (Több pontos útvonallal) ---
            GameStateSave.VehicleSave busSave = new GameStateSave.VehicleSave();
            busSave.type = "BUS";
            busSave.x = 100f;
            busSave.y = 200f;
            busSave.fulfillment = 85;
            
            busSave.path.add(new GameStateSave.PointSave(100f, 200f));
            busSave.path.add(new GameStateSave.PointSave(150f, 250f));
            busSave.deliveryPath.add(new GameStateSave.PointSave(100f, 200f));
            busSave.deliveryPath.add(new GameStateSave.PointSave(150f, 250f));
            busSave.deliveryPath.add(new GameStateSave.PointSave(200f, 300f));
            busSave.currentTargetIndex = 1;

            GameStateSave.VehicleSave truckSave = new GameStateSave.VehicleSave();
            truckSave.type = "TRUCK";
            truckSave.x = 300f;
            truckSave.y = 400f;
            truckSave.fulfillment = 40;
            
            truckSave.path.add(new GameStateSave.PointSave(300f, 400f));
            truckSave.currentTargetIndex = 0;

            save.vehicles.add(busSave);
            save.vehicles.add(truckSave);

            game2.loadFromSave(save);

            // Kinyerjük a játékost és ellenőrizzük a flottát
            Field playerField = Game2.class.getDeclaredField("player");
            playerField.setAccessible(true);
            Player player = (Player) playerField.get(game2);

            ArrayList<Vehicle> vehicles = player.getMyVehicles();
            assertEquals(2, vehicles.size(), "Hiba: Pontosan 2 járműnek kell lennie a betöltés után a flottában!");

            boolean foundBus = false;
            boolean foundTruck = false;

            for(Vehicle v : vehicles) {
                if (v instanceof io.github.some_example_name.VehicleType.Bus) {
                    foundBus = true;
                    assertEquals(100f, v.getPosition().x, "A busz X koordinátája hibás!");
                    assertEquals(85, v.getFulfillment(), "A busz állapota nem töltődött be megfelelően!");
                    
                    assertNotNull(v.getPath(), "Hiba: A busz path-ja null!");
                    assertEquals(2, v.getPath().size(), "Hiba: A busz path mérete nem egyezik!");
                    assertEquals(150f, v.getPath().get(1).x, "Hiba: A path 2. pontjának X koordinátája hibás!");
                    
                    assertNotNull(v.getDeliveryPath(), "Hiba: A busz deliveryPath-ja null!");
                    assertEquals(3, v.getDeliveryPath().size(), "Hiba: A busz deliveryPath mérete nem egyezik!");
                    assertEquals(1, v.getCurrentTargetIndex(), "Hiba: A busz currentTargetIndex nem állt helyre!");
                    
                } else if (v instanceof io.github.some_example_name.VehicleType.Truck) {
                    foundTruck = true;
                    assertEquals(300f, v.getPosition().x, "A kamion X koordinátája hibás!");
                    assertEquals(40, v.getFulfillment(), "A kamion állapota nem töltődött be megfelelően!");
                    
                    assertNotNull(v.getPath(), "Hiba: A kamion path-ja null!");
                    assertEquals(1, v.getPath().size(), "Hiba: A kamion path mérete nem egyezik!");
                    assertNull(v.getDeliveryPath(), "Hiba: A kamion deliveryPath-jának null-nak kellene lennie, mivel üres volt a mentésben!");
                    assertEquals(0, v.getCurrentTargetIndex(), "Hiba: A kamion currentTargetIndex nem állt helyre!");
                }
            }

            assertTrue(foundBus, "Hiba: A mentett Busz egyáltalán nem jött létre!");
            assertTrue(foundTruck, "Hiba: A mentett Kamion egyáltalán nem jött létre!");

        } catch(Exception e) {
            fail("Hiba a Jármű betöltés tesztben: " + e.getMessage());
        } finally {
            Gdx.graphics = originalGraphics;
        }
    }

    @Test
    public void testGameOverTriggeredWhenMoneyIsNegative() {
        Graphics originalGraphics = Gdx.graphics;
        try (
            MockedConstruction<OrthographicCamera> mockCam = Mockito.mockConstruction(OrthographicCamera.class, (mock, context) -> {
                try {
                    Field posField = Camera.class.getDeclaredField("position");
                    posField.setAccessible(true);
                    posField.set(mock, new Vector3());
                } catch (Exception e) {}
            });
            MockedConstruction<Texture> mockedTex = Mockito.mockConstruction(Texture.class);
            MockedConstruction<Hud> mockHud = Mockito.mockConstruction(Hud.class, (mock, context) -> {
                Stage mockStage = Mockito.mock(Stage.class);
                Mockito.when(mock.getStage()).thenReturn(mockStage);
            });
            MockedConstruction<GarageScreen> mockGarage = Mockito.mockConstruction(GarageScreen.class)
        ) {
            Gdx.graphics = Mockito.mock(Graphics.class);
            Mockito.when(Gdx.graphics.getWidth()).thenReturn(1280);
            Mockito.when(Gdx.graphics.getHeight()).thenReturn(720);

            SpriteBatch mockBatch = Mockito.mock(SpriteBatch.class);
            ShapeRenderer mockShape = Mockito.mock(ShapeRenderer.class);

            // Játék indítása 1000 kezdőtőkével
            Game2 game2 = new Game2(mockBatch, mockShape, "Csőd Elek", 1000, "test_save.json");

            Field playerField = Game2.class.getDeclaredField("player");
            playerField.setAccessible(true);
            Player player = (Player) playerField.get(game2);

            Field hudField = Game2.class.getDeclaredField("hud");
            hudField.setAccessible(true);
            Hud hud = (Hud) hudField.get(game2);

            Field mapField = Game2.class.getDeclaredField("map");
            mapField.setAccessible(true);
            Map map = (Map) mapField.get(game2);

            // Készítünk egy "Kémet" (Spy) a Map-ről, hogy le tudjuk hallgatni a metódushívásokat rajta
            Map spyMap = Mockito.spy(map);
            mapField.set(game2, spyMap);
            
            player.getWallet().spendMoney(1500);
            assertTrue(player.getMoney() < 0, "Hiba: A pénznek negatívnak kell lennie a teszthez!");

            game2.act(1.0f);

            Mockito.verify(spyMap, Mockito.times(1)).StopMap();
            Mockito.verify(hud, Mockito.times(1)).showGameOver();

            Field stateField = Game2.class.getDeclaredField("gameState");
            stateField.setAccessible(true);
            assertEquals(GameState.GAME_OVER, stateField.get(game2), "Hiba: A játék állapota nem váltott GAME_OVER-re!");

        } catch (Exception e) {
            fail("Hiba a Game Over tesztben: " + e.getMessage());
        } finally {
            Gdx.graphics = originalGraphics;
        }
    }

    @Test
    public void testGame2DeltaSpikeProtection() {
        Graphics originalGraphics = Gdx.graphics;
        try (
            MockedConstruction<OrthographicCamera> mockCam = Mockito.mockConstruction(OrthographicCamera.class, (mock, context) -> {
                try {
                    Field posField = Camera.class.getDeclaredField("position");
                    posField.setAccessible(true);
                    posField.set(mock, new Vector3());
                } catch (Exception e) {}
            });
            MockedConstruction<Texture> mockedTex = Mockito.mockConstruction(Texture.class);
            MockedConstruction<Hud> mockHud = Mockito.mockConstruction(Hud.class, (mock, context) -> {
                Stage mockStage = Mockito.mock(Stage.class);
                Mockito.when(mock.getStage()).thenReturn(mockStage);
                Mockito.when(mock.getGameSpeed()).thenReturn(1.0f); 
            });
            MockedConstruction<GarageScreen> mockGarage = Mockito.mockConstruction(GarageScreen.class)
        ) {
            Gdx.graphics = Mockito.mock(Graphics.class);
            Mockito.when(Gdx.graphics.getWidth()).thenReturn(1280);
            Mockito.when(Gdx.graphics.getHeight()).thenReturn(720);

            SpriteBatch mockBatch = Mockito.mock(SpriteBatch.class);
            ShapeRenderer mockShape = Mockito.mock(ShapeRenderer.class);

            Game2 game2 = new Game2(mockBatch, mockShape, "Delta Teszter", 1000, "test_save.json");

            Field mapField = Game2.class.getDeclaredField("map");
            mapField.setAccessible(true);
            Map map = (Map) mapField.get(game2);
            Map spyMap = Mockito.spy(map);
            mapField.set(game2, spyMap);

            game2.act(5.0f);

            Mockito.verify(spyMap, Mockito.times(1)).update(0.1f);

        } catch (Exception e) {
            fail("Hiba a Delta Spike tesztben: " + e.getMessage());
        } finally {
            Gdx.graphics = originalGraphics;
        }
    }

    @Test
    public void testGame2StaticMemoryCleanupOnLoad() {
        Graphics originalGraphics = Gdx.graphics;
        try (
            MockedConstruction<OrthographicCamera> mockCam = Mockito.mockConstruction(OrthographicCamera.class, (mock, context) -> {
                try {
                    Field posField = Camera.class.getDeclaredField("position");
                    posField.setAccessible(true);
                    posField.set(mock, new Vector3());
                } catch (Exception e) {}
            });
            MockedConstruction<Texture> mockedTex = Mockito.mockConstruction(Texture.class);
            MockedConstruction<Hud> mockHud = Mockito.mockConstruction(Hud.class, (mock, context) -> {
                Stage mockStage = Mockito.mock(Stage.class);
                Mockito.when(mock.getStage()).thenReturn(mockStage);
            });
            MockedConstruction<GarageScreen> mockGarage = Mockito.mockConstruction(GarageScreen.class)
        ) {
            Gdx.graphics = Mockito.mock(Graphics.class);
            Mockito.when(Gdx.graphics.getWidth()).thenReturn(1280);
            Mockito.when(Gdx.graphics.getHeight()).thenReturn(720);

            SpriteBatch mockBatch = Mockito.mock(SpriteBatch.class);
            ShapeRenderer mockShape = Mockito.mock(ShapeRenderer.class);

            Game2 game2 = new Game2(mockBatch, mockShape, "Takarító", 1000, "test_save.json");

            QueueManager.waitingVehicles.add(new QueueManager.WaitingVehicle(new Object(), new Vector2(0,0), new Vector2(0,0)));
            io.github.some_example_name.VehicleType.Vehicle.allVehicleSnapshots.add(
                new io.github.some_example_name.OvertakeHelper.VehicleSnapshot(new Vector2(0,0), 0f)
            );

            assertFalse(QueueManager.waitingVehicles.isEmpty(), "Teszt hiba: Nem sikerült feltölteni a QueueManager-t!");
            assertFalse(io.github.some_example_name.VehicleType.Vehicle.allVehicleSnapshots.isEmpty(), "Teszt hiba: Nem sikerült feltölteni a Snapshotokat!");

            GameStateSave emptySave = new GameStateSave();
            game2.loadFromSave(emptySave);

            assertTrue(QueueManager.waitingVehicles.isEmpty(), "Hiba: A betöltés NEM törölte a QueueManager szellemautóit!");
            assertTrue(io.github.some_example_name.VehicleType.Vehicle.allVehicleSnapshots.isEmpty(), "Hiba: A betöltés NEM törölte a Vehicle snapshotokat!");

        } catch (Exception e) {
            fail("Hiba a Statikus Memória törlése tesztben: " + e.getMessage());
        } finally {
            Gdx.graphics = originalGraphics;
        }
    }
    // endregion

    // region MINE SCREEN TESZTEK
    
    @Test
    public void testMineScreenOfferSelectionAndNavigation() {
        Player mockPlayer = mock(Player.class);
        Map mockMap = mock(Map.class);
        Stop mockStop = mock(Stop.class);

        Offer mockOffer = mock(Offer.class, Mockito.RETURNS_DEEP_STUBS);
        when(mockOffer.getReward()).thenReturn(5000);
        when(mockOffer.getState()).thenReturn(OfferState.UNDELIVERED);
        when(mockOffer.isRouteValid(mockMap)).thenReturn(true); 
        
        Tile mockFrom = mock(Tile.class);
        Tile mockTo = mock(Tile.class);
        when(mockOffer.getFrom()).thenReturn(mockFrom);
        when(mockOffer.getTo()).thenReturn(mockTo);
        ArrayList<Vector2> validRoute = new ArrayList<>();
        validRoute.add(new Vector2(10, 10));
        when(mockMap.buildPathBetween(any(), any())).thenReturn(validRoute);

        ArrayList<Offer> offers = new ArrayList<>();
        offers.add(mockOffer);

        Skin skin = createMockSkin();
        MineScreen mineScreen = new MineScreen(skin, mockPlayer, offers, mockMap, mock(Runnable.class), "BÁNYA");
        mineScreen.show();

        try {
            java.lang.reflect.Field stageField = mineScreen.getClass().getDeclaredField("stage");
            stageField.setAccessible(true);
            Stage stage = (Stage) stageField.get(mineScreen);

            java.util.List<TextButton> selectBtns = findAllButtonsByText(stage.getRoot(), "Kiválasztás");
            assertFalse(selectBtns.isEmpty(), "Hiba: Nem jelent meg az ajánlat Kiválasztás gombja!");
            assertFalse(selectBtns.get(0).isDisabled(), "Hiba: Az érvényes útvonalú ajánlat gombja le van tiltva!");
            simulateClick(selectBtns.get(0));

            TextButton backBtn = findButtonByText(mineScreen, "< Vissza az ajánlatokhoz");
            assertNotNull(backBtn, "Hiba: Nem jelent meg a Vissza gomb az ajánlat kiválasztása után!");

            simulateClick(backBtn);

            selectBtns = findAllButtonsByText(stage.getRoot(), "Kiválasztás");
            assertFalse(selectBtns.isEmpty(), "Hiba: Visszalépés után nem jelentek meg újra az ajánlatok!");

        } catch (Exception e) {
            fail("Reflection hiba a MineScreen navigációs tesztben: " + e.getMessage());
        }
    }

    @Test
    public void testMineScreenVehicleAssignmentAndRouting() {
        Player mockPlayer = mock(Player.class);
        Map mockMap = mock(Map.class);

        Offer mockOffer = mock(Offer.class, Mockito.RETURNS_DEEP_STUBS);
        when(mockOffer.getState()).thenReturn(OfferState.UNDELIVERED);
        when(mockOffer.isRouteValid(mockMap)).thenReturn(true); 
        
        Tile mockFactoryTile = mock(Tile.class);
        when(mockFactoryTile.getTypeName()).thenReturn("Teszt Gyár");
        when(mockMap.getRandomFactory()).thenReturn(mockFactoryTile);
        // getTo() mindig valid értéket ad vissza ← JAVÍTÁS (nem null, null sorrend)
        when(mockOffer.getTo()).thenReturn(mockFactoryTile);
        
        ArrayList<Vector2> validRoute = new ArrayList<>();
        validRoute.add(new Vector2(10, 10));
        when(mockMap.buildPathBetween(any(), any())).thenReturn(validRoute);

        ArrayList<Offer> offers = new ArrayList<>();
        offers.add(mockOffer);

        io.github.some_example_name.VehicleType.Truck mockTruck = mock(io.github.some_example_name.VehicleType.Truck.class);
        when(mockTruck.getName()).thenReturn("Teszt Kamion");
        when(mockTruck.getFulfillment()).thenReturn(100);
        when(mockTruck.hasAssignment()).thenReturn(false);
        when(mockTruck.getCategory()).thenAnswer(inv -> mockOffer.getCargoType().getRequiredVehicleCategory());

        ArrayList<Vehicle> fleet = new ArrayList<>();
        fleet.add(mockTruck);
        when(mockPlayer.getMyVehicles()).thenReturn(fleet);

        Skin skin = createMockSkin();
        MineScreen mineScreen = new MineScreen(skin, mockPlayer, offers, mockMap, mock(Runnable.class), "BÁNYA");
        mineScreen.show();

        try {
            java.lang.reflect.Field stageField = mineScreen.getClass().getDeclaredField("stage");
            stageField.setAccessible(true);
            Stage stage = (Stage) stageField.get(mineScreen);

            simulateClick(findAllButtonsByText(stage.getRoot(), "Kiválasztás").get(0));

            java.util.List<TextButton> assignBtns = findAllButtonsByText(stage.getRoot(), "Hozzárendel");
            assertFalse(assignBtns.isEmpty(), "Hiba: Nem jelent meg a Hozzárendel gomb!");
            
            TextButton assignBtn = assignBtns.get(0);
            assertFalse(assignBtn.isDisabled(), "Hiba: A tökéletes kamion gombja indokolatlanul le van tiltva!");
            simulateClick(assignBtn);

    
            verify(mockOffer, never()).setTo(any());
            verify(mockTruck, times(1)).assignOffer(eq(mockOffer), eq(validRoute));

        } catch (Exception e) {
            fail("Reflection hiba a MineScreen assignment tesztben: " + e.getMessage());
        }
    }

    @Test
    public void testMineScreenNegativeCases() {
        Player mockPlayer = mock(Player.class);
        Map mockMap = mock(Map.class);

        Offer mockInProgressOffer = mock(Offer.class, Mockito.RETURNS_DEEP_STUBS);
        when(mockInProgressOffer.getState()).thenReturn(OfferState.IN_PROGRESS);
        when(mockInProgressOffer.getReward()).thenReturn(1000);
        when(mockInProgressOffer.isRouteValid(mockMap)).thenReturn(false); 

        Offer mockNoRouteOffer = mock(Offer.class, Mockito.RETURNS_DEEP_STUBS);
        when(mockNoRouteOffer.getState()).thenReturn(OfferState.UNDELIVERED);
        when(mockNoRouteOffer.getReward()).thenReturn(1500);
        when(mockNoRouteOffer.getFrom()).thenReturn(null);
        when(mockNoRouteOffer.getTo()).thenReturn(null);
        when(mockNoRouteOffer.isRouteValid(mockMap)).thenReturn(false); 

        Offer mockValidOffer = mock(Offer.class, Mockito.RETURNS_DEEP_STUBS);
        when(mockValidOffer.getState()).thenReturn(OfferState.UNDELIVERED);
        when(mockValidOffer.getReward()).thenReturn(2000);
        when(mockValidOffer.isRouteValid(mockMap)).thenReturn(true); 
        Tile mockFrom = mock(Tile.class);
        Tile mockTo = mock(Tile.class);
        when(mockValidOffer.getFrom()).thenReturn(mockFrom);
        when(mockValidOffer.getTo()).thenReturn(mockTo);
        ArrayList<Vector2> validRoute = new ArrayList<>();
        validRoute.add(new Vector2(10, 10));
        when(mockMap.buildPathBetween(mockFrom, mockTo)).thenReturn(validRoute);

        ArrayList<Offer> offers = new ArrayList<>();
        offers.add(mockInProgressOffer);
        offers.add(mockNoRouteOffer);
        offers.add(mockValidOffer);

        ArrayList<Vehicle> fleet = new ArrayList<>();
        when(mockPlayer.getMyVehicles()).thenReturn(fleet);

        Skin skin = createMockSkin();
        MineScreen mineScreen = new MineScreen(skin, mockPlayer, offers, mockMap, mock(Runnable.class), "BÁNYA");
        mineScreen.show();

        try {
            java.lang.reflect.Field stageField = mineScreen.getClass().getDeclaredField("stage");
            stageField.setAccessible(true);
            Stage stage = (Stage) stageField.get(mineScreen);

            java.util.List<TextButton> selectBtns = findAllButtonsByText(stage.getRoot(), "Kiválasztás");
            assertEquals(3, selectBtns.size(), "Hiba: Nem 3 ajánlat jelent meg!");
            assertTrue(selectBtns.get(0).isDisabled(), "Hiba: A folyamatban lévő ajánlat gombja nincs letiltva!");
            assertTrue(selectBtns.get(1).isDisabled(), "Hiba: Az érvénytelen útvonalú ajánlat gombja nincs letiltva!");
            assertFalse(selectBtns.get(2).isDisabled(), "Hiba: Az érvényes ajánlat gombja indokolatlanul le van tiltva!");

            simulateClick(selectBtns.get(2));

            assertNotNull(findLabelByText(mineScreen, "Nincs járműved a flotta listában!"), "Hiba: Nem jelent meg az üres flotta üzenet!");

            io.github.some_example_name.VehicleType.Truck brokenTruck = mock(io.github.some_example_name.VehicleType.Truck.class);
            when(brokenTruck.getFulfillment()).thenReturn(30);
            when(brokenTruck.getCategory()).thenAnswer(inv -> mockValidOffer.getCargoType().getRequiredVehicleCategory());
            
            io.github.some_example_name.VehicleType.Truck busyTruck = mock(io.github.some_example_name.VehicleType.Truck.class);
            when(busyTruck.getFulfillment()).thenReturn(100);
            when(busyTruck.hasAssignment()).thenReturn(true);
            when(busyTruck.getCategory()).thenAnswer(inv -> mockValidOffer.getCargoType().getRequiredVehicleCategory());

            fleet.add(brokenTruck);
            fleet.add(busyTruck);

            mineScreen.refreshUI();

            java.util.List<TextButton> assignBtns = findAllButtonsByText(stage.getRoot(), "Hozzárendel");
            assertEquals(2, assignBtns.size());
            assertTrue(assignBtns.get(0).isDisabled(), "Hiba: A sérült kamion nincs letiltva!");
            assertTrue(assignBtns.get(1).isDisabled(), "Hiba: A dolgozó kamion nincs letiltva!");

            io.github.some_example_name.VehicleType.Truck perfectTruck = mock(io.github.some_example_name.VehicleType.Truck.class);
            when(perfectTruck.getFulfillment()).thenReturn(100);
            when(perfectTruck.hasAssignment()).thenReturn(false);
            when(perfectTruck.getCategory()).thenAnswer(inv -> mockValidOffer.getCargoType().getRequiredVehicleCategory());
            fleet.add(perfectTruck);

            mineScreen.refreshUI();

            when(mockMap.buildPathBetween(any(), any())).thenReturn(new ArrayList<>());

            assignBtns = findAllButtonsByText(stage.getRoot(), "Hozzárendel");
            simulateClick(assignBtns.get(2));

            verify(perfectTruck, never()).assignOffer(any(), any());

        } catch (Exception e) {
            fail("Reflection hiba a MineScreen negatív tesztben: " + e.getMessage());
        }
    }

    // endregion

    // region CITY SCREEN TESZTEK
    @Test
    public void testCityScreenEmptyStateAndClose() {
        Player mockPlayer = mock(Player.class);
        Map mockMap = mock(Map.class);
        City mockCity = mock(City.class);
        Runnable mockClose = mock(Runnable.class);

        // A városnak nincsenek igényei
        when(mockCity.getCityName()).thenReturn("Teszt Város");
        when(mockCity.getDemandOffers()).thenReturn(new ArrayList<>());

        Skin skin = createMockSkin();
        CityScreen cityScreen = new CityScreen(skin, mockPlayer, mockCity, mockMap, mockClose);
        cityScreen.show();

        assertNotNull(findLabelByText(cityScreen, "Nincsenek jelenleg kielégítetlen igények."), "Hiba: Nem jelent meg az üres állapot üzenete!");

        // ESC gombbal történő bezárás ellenőrzése
        Input originalInput = Gdx.input;
        try {
            Gdx.input = mock(Input.class);
            when(Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)).thenReturn(true);
            
            cityScreen.update();

            verify(mockClose, times(1)).run();
            assertFalse(cityScreen.isVisible(), "Hiba: A képernyő nem tűnt el az ESC megnyomása után!");
        } finally {
            Gdx.input = originalInput;
        }
    }

    @Test
    public void testCityScreenOfferSelectionAndNavigation() {
        Player mockPlayer = mock(Player.class);
        Map mockMap = mock(Map.class);
        City mockCity = mock(City.class);

        Offer mockOffer = mock(Offer.class, Mockito.RETURNS_DEEP_STUBS);
        when(mockOffer.getState()).thenReturn(OfferState.UNDELIVERED);
        when(mockOffer.getReward()).thenReturn(500);
        
        Tile mockFrom = mock(Tile.class);
        when(mockOffer.getFrom()).thenReturn(mockFrom);
        when(mockOffer.getTo()).thenReturn(mockCity);
        when(mockOffer.isRouteValid(mockMap)).thenReturn(true); 
        
        ArrayList<Vector2> validRoute = new ArrayList<>();
        validRoute.add(new Vector2(5, 5));
        when(mockMap.buildPathBetween(any(), any())).thenReturn(validRoute);

        ArrayList<Offer> demands = new ArrayList<>();
        demands.add(mockOffer);

        when(mockCity.getCityName()).thenReturn("Teszt Város");
        when(mockCity.getDemandOffers()).thenReturn(demands);

        Skin skin = createMockSkin();
        CityScreen cityScreen = new CityScreen(skin, mockPlayer, mockCity, mockMap, mock(Runnable.class));
        cityScreen.show();

        try {
            Field stageField = cityScreen.getClass().getDeclaredField("stage");
            stageField.setAccessible(true);
            Stage stage = (Stage) stageField.get(cityScreen);

            List<TextButton> selectBtns = findAllButtonsByText(stage.getRoot(), "Kiválaszt");
            assertFalse(selectBtns.isEmpty(), "Hiba: Nem jelent meg a Kiválaszt gomb!");
            assertFalse(selectBtns.get(0).isDisabled(), "Hiba: Az érvényes útvonalú igény gombja le van tiltva!");
            simulateClick(selectBtns.get(0));

            TextButton backBtn = findButtonByText(cityScreen, "Vissza");
            assertNotNull(backBtn, "Hiba: Nem jelent meg a Vissza gomb az igény kiválasztása után!");
            simulateClick(backBtn);

            selectBtns = findAllButtonsByText(stage.getRoot(), "Kiválaszt");
            assertFalse(selectBtns.isEmpty(), "Hiba: Visszalépés után nem jelentek meg újra az igények!");
        } catch (Exception e) {
            fail("Reflection hiba a CityScreen navigációs tesztben: " + e.getMessage());
        }
    }

    @Test
    public void testCityScreenNegativeCases() {
        Player mockPlayer = mock(Player.class);
        Map mockMap = mock(Map.class);
        City mockCity = mock(City.class);

        Offer mockInProgressOffer = mock(Offer.class, Mockito.RETURNS_DEEP_STUBS);
        when(mockInProgressOffer.getState()).thenReturn(OfferState.IN_PROGRESS);
        when(mockInProgressOffer.isRouteValid(mockMap)).thenReturn(false); 

        Offer mockNoRouteOffer = mock(Offer.class, Mockito.RETURNS_DEEP_STUBS);
        when(mockNoRouteOffer.getState()).thenReturn(OfferState.UNDELIVERED);
        when(mockNoRouteOffer.getFrom()).thenReturn(null);
        when(mockNoRouteOffer.getTo()).thenReturn(null);
        when(mockNoRouteOffer.isRouteValid(mockMap)).thenReturn(false); 

        Offer mockValidOffer = mock(Offer.class, Mockito.RETURNS_DEEP_STUBS);
        when(mockValidOffer.getState()).thenReturn(OfferState.UNDELIVERED);
        Tile mockFrom = mock(Tile.class);
        when(mockValidOffer.getFrom()).thenReturn(mockFrom);
        when(mockValidOffer.getTo()).thenReturn(mockCity);
        when(mockValidOffer.isRouteValid(mockMap)).thenReturn(true); 
        ArrayList<Vector2> validRoute = new ArrayList<>();
        validRoute.add(new Vector2(5, 5));
        when(mockMap.buildPathBetween(mockFrom, mockCity)).thenReturn(validRoute);

        ArrayList<Offer> demands = new ArrayList<>();
        demands.add(mockInProgressOffer);
        demands.add(mockNoRouteOffer);
        demands.add(mockValidOffer);
        when(mockCity.getDemandOffers()).thenReturn(demands);
        when(mockCity.getCityName()).thenReturn("Teszt Város");

        when(mockPlayer.getMyVehicles()).thenReturn(new ArrayList<>());

        Skin skin = createMockSkin();
        CityScreen cityScreen = new CityScreen(skin, mockPlayer, mockCity, mockMap, mock(Runnable.class));
        cityScreen.show();

        try {
            Field stageField = cityScreen.getClass().getDeclaredField("stage");
            stageField.setAccessible(true);
            Stage stage = (Stage) stageField.get(cityScreen);

            List<TextButton> selectBtns = findAllButtonsByText(stage.getRoot(), "Kiválaszt");
            assertEquals(3, selectBtns.size(), "Hiba: Nem 3 igény jelent meg!");
            assertTrue(selectBtns.get(0).isDisabled(), "Hiba: A folyamatban lévő igény nincs letiltva!");
            assertTrue(selectBtns.get(1).isDisabled(), "Hiba: Az érvénytelen útvonalú igény nincs letiltva!");
            assertFalse(selectBtns.get(2).isDisabled(), "Hiba: Az érvényes igény indokolatlanul le van tiltva!");

            simulateClick(selectBtns.get(2));

            assertNotNull(findLabelByText(cityScreen, "Nincs megfelelő jármű a flottában."), "Hiba: Nem jelent meg a hiányzó flotta üzenet!");

            io.github.some_example_name.VehicleType.Truck brokenTruck = mock(io.github.some_example_name.VehicleType.Truck.class);
            when(brokenTruck.getFulfillment()).thenReturn(30);
            when(brokenTruck.getCategory()).thenAnswer(inv -> mockValidOffer.getCargoType().getRequiredVehicleCategory());

            io.github.some_example_name.VehicleType.Truck busyTruck = mock(io.github.some_example_name.VehicleType.Truck.class);
            when(busyTruck.getFulfillment()).thenReturn(100);
            when(busyTruck.hasAssignment()).thenReturn(true);
            when(busyTruck.getCategory()).thenAnswer(inv -> mockValidOffer.getCargoType().getRequiredVehicleCategory());

            io.github.some_example_name.VehicleType.Truck perfectTruck = mock(io.github.some_example_name.VehicleType.Truck.class);
            when(perfectTruck.getFulfillment()).thenReturn(100);
            when(perfectTruck.hasAssignment()).thenReturn(false);
            when(perfectTruck.getCategory()).thenAnswer(inv -> mockValidOffer.getCargoType().getRequiredVehicleCategory());

            ArrayList<Vehicle> fleet = new ArrayList<>();
            fleet.add(brokenTruck);
            fleet.add(busyTruck);
            fleet.add(perfectTruck);
            when(mockPlayer.getMyVehicles()).thenReturn(fleet);

            cityScreen.refreshUI();

            List<TextButton> sendBtns = findAllButtonsByText(stage.getRoot(), "Küldés");
            assertEquals(3, sendBtns.size());
            assertTrue(sendBtns.get(0).isDisabled(), "Hiba: A sérült kamion gombja nincs letiltva!");
            assertTrue(sendBtns.get(1).isDisabled(), "Hiba: A dolgozó kamion gombja nincs letiltva!");

            when(mockMap.getNearestFactory(any())).thenReturn(null);
            simulateClick(sendBtns.get(2));
            verify(perfectTruck, never()).assignOffer(any(), any());

            Factory mockFactory = mock(Factory.class);
            when(mockMap.getNearestFactory(any())).thenReturn(mockFactory);
            when(mockMap.buildPathBetween(any(), any())).thenReturn(new ArrayList<>());
            simulateClick(sendBtns.get(2));
            verify(perfectTruck, never()).assignOffer(any(), any());

        } catch (Exception e) {
            fail("Reflection hiba a CityScreen negatív tesztben: " + e.getMessage());
        }
    }

    @Test
    public void testCityScreenVehicleAssignmentAndRouting() {
        Player mockPlayer = mock(Player.class);
        Map mockMap = mock(Map.class);
        City mockCity = mock(City.class);

        Offer mockOffer = mock(Offer.class, Mockito.RETURNS_DEEP_STUBS);
        when(mockOffer.getState()).thenReturn(OfferState.UNDELIVERED);
        when(mockOffer.isRouteValid(mockMap)).thenReturn(true); 
        
        ArrayList<Offer> demands = new ArrayList<>();
        demands.add(mockOffer);
        when(mockCity.getCityName()).thenReturn("Teszt Város");
        when(mockCity.getDemandOffers()).thenReturn(demands);

        Factory mockFactory = mock(Factory.class);
        when(mockMap.getNearestFactory(mockCity)).thenReturn(mockFactory);
        
        ArrayList<Vector2> validRoute = new ArrayList<>();
        validRoute.add(new Vector2(5, 5));
        when(mockMap.buildPathBetween(any(), any())).thenReturn(validRoute);

        io.github.some_example_name.VehicleType.Truck mockTruck = mock(io.github.some_example_name.VehicleType.Truck.class);
        when(mockTruck.getName()).thenReturn("Teszt Kamion");
        when(mockTruck.getFulfillment()).thenReturn(100);
        when(mockTruck.hasAssignment()).thenReturn(false);
        when(mockTruck.getCategory()).thenAnswer(inv -> mockOffer.getCargoType().getRequiredVehicleCategory());

        ArrayList<Vehicle> fleet = new ArrayList<>();
        fleet.add(mockTruck);
        when(mockPlayer.getMyVehicles()).thenReturn(fleet);

        Skin skin = createMockSkin();
        CityScreen cityScreen = new CityScreen(skin, mockPlayer, mockCity, mockMap, mock(Runnable.class));
        cityScreen.show();

        try {
            Field stageField = cityScreen.getClass().getDeclaredField("stage");
            stageField.setAccessible(true);
            Stage stage = (Stage) stageField.get(cityScreen);

            simulateClick(findAllButtonsByText(stage.getRoot(), "Kiválaszt").get(0));

            List<TextButton> sendBtns = findAllButtonsByText(stage.getRoot(), "Küldés");
            assertFalse(sendBtns.isEmpty(), "Hiba: Nem jelent meg a Küldés gomb!");
            simulateClick(sendBtns.get(0));

            verify(mockMap, times(1)).getNearestFactory(mockCity);
            verify(mockMap, times(1)).buildPathBetween(mockFactory, mockCity);
            verify(mockTruck, times(1)).assignOffer(eq(mockOffer), eq(validRoute));

        } catch (Exception e) {
            fail("Reflection hiba a CityScreen hozzárendelési tesztben: " + e.getMessage());
        }
    }

    // endregion

    // region FACTORY SCREEN TESZTEK
    @Test
    public void testFactoryScreenEmptyStateAndClose() {
        Player mockPlayer = mock(Player.class);
        Factory mockFactory = mock(Factory.class);
        Map mockMap = mock(Map.class);
        Runnable mockClose = mock(Runnable.class);

        // Szimuláljuk, hogy a térképen nincsenek városok (vagy nincsenek igények)
        when(mockMap.getCities()).thenReturn(new ArrayList<>());
        when(mockFactory.getX()).thenReturn(10);
        when(mockFactory.getY()).thenReturn(15);

        Skin skin = createMockSkin();
        FactoryScreen factoryScreen = new FactoryScreen(skin, mockPlayer, mockFactory, mockMap, mockClose);
        factoryScreen.show();

        assertNotNull(findLabelByText(factoryScreen, "Jelenleg nincs elérhető városi igény."), "Hiba: Nem jelent meg az üres állapot üzenete!");

        Input originalInput = Gdx.input;
        try {
            Gdx.input = mock(Input.class);
            when(Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)).thenReturn(true);
            
            factoryScreen.update();

            verify(mockClose, times(1)).run();
            assertFalse(factoryScreen.isVisible(), "Hiba: A képernyő nem tűnt el az ESC megnyomása után!");
        } finally {
            Gdx.input = originalInput;
        }
    }

    @Test
    public void testFactoryScreenOfferSelectionAndNavigation() {
        Player mockPlayer = mock(Player.class);
        Factory mockFactory = mock(Factory.class);
        Map mockMap = mock(Map.class);
        City mockCity = mock(City.class);

        when(mockCity.getCityName()).thenReturn("Teszt Város");

        Offer mockOffer = mock(Offer.class, Mockito.RETURNS_DEEP_STUBS);
        when(mockOffer.getState()).thenReturn(OfferState.UNDELIVERED);
        when(mockOffer.getReward()).thenReturn(500);
        when(mockOffer.getTo()).thenReturn(mockCity);
        when(mockOffer.isRouteValid(mockMap)).thenReturn(true); 
        
        Tile mockFrom = mock(Tile.class);
        when(mockOffer.getFrom()).thenReturn(mockFrom);
        ArrayList<Vector2> validRoute = new ArrayList<>();
        validRoute.add(new Vector2(5, 5));
        when(mockMap.buildPathBetween(any(), any())).thenReturn(validRoute);

        ArrayList<Offer> demands = new ArrayList<>();
        demands.add(mockOffer);
        when(mockCity.getDemandOffers()).thenReturn(demands);

        ArrayList<City> cities = new ArrayList<>();
        cities.add(mockCity);
        when(mockMap.getCities()).thenReturn(cities);

        Skin skin = createMockSkin();
        FactoryScreen factoryScreen = new FactoryScreen(skin, mockPlayer, mockFactory, mockMap, mock(Runnable.class));
        factoryScreen.show();

        try {
            Field stageField = factoryScreen.getClass().getDeclaredField("stage");
            stageField.setAccessible(true);
            Stage stage = (Stage) stageField.get(factoryScreen);

            List<TextButton> selectBtns = findAllButtonsByText(stage.getRoot(), "Kiválaszt");
            assertFalse(selectBtns.isEmpty(), "Hiba: Nem jelent meg a Kiválaszt gomb!");
            assertFalse(selectBtns.get(0).isDisabled(), "Hiba: Az érvényes útvonalú igény gombja le van tiltva!");
            simulateClick(selectBtns.get(0));

            TextButton backBtn = findButtonByText(factoryScreen, "Vissza");
            assertNotNull(backBtn, "Hiba: Nem jelent meg a Vissza gomb az igény kiválasztása után!");
            simulateClick(backBtn);

            selectBtns = findAllButtonsByText(stage.getRoot(), "Kiválaszt");
            assertFalse(selectBtns.isEmpty(), "Hiba: Visszalépés után nem jelentek meg újra az igények!");
        } catch (Exception e) {
            fail("Reflection hiba a FactoryScreen navigációs tesztben: " + e.getMessage());
        }
    }

    @Test
    public void testFactoryScreenNegativeCases() {
        Player mockPlayer = mock(Player.class);
        Factory mockFactory = mock(Factory.class);
        Map mockMap = mock(Map.class);
        City mockCity = mock(City.class);

        when(mockCity.getCityName()).thenReturn("Teszt Város");

        Offer mockNoRouteOffer = mock(Offer.class, Mockito.RETURNS_DEEP_STUBS);
        when(mockNoRouteOffer.getState()).thenReturn(OfferState.UNDELIVERED);
        when(mockNoRouteOffer.getReward()).thenReturn(300);
        when(mockNoRouteOffer.getTo()).thenReturn(mockCity);
        when(mockNoRouteOffer.getFrom()).thenReturn(null);
        when(mockNoRouteOffer.isRouteValid(mockMap)).thenReturn(false); 

        Offer mockValidOffer = mock(Offer.class, Mockito.RETURNS_DEEP_STUBS);
        when(mockValidOffer.getState()).thenReturn(OfferState.UNDELIVERED);
        when(mockValidOffer.getTo()).thenReturn(mockCity);
        Tile mockFrom = mock(Tile.class);
        when(mockValidOffer.getFrom()).thenReturn(mockFrom);
        when(mockValidOffer.isRouteValid(mockMap)).thenReturn(true); 
        ArrayList<Vector2> validRoute = new ArrayList<>();
        validRoute.add(new Vector2(5, 5));
        when(mockMap.buildPathBetween(mockFrom, mockCity)).thenReturn(validRoute);

        ArrayList<Offer> demands = new ArrayList<>();
        demands.add(mockNoRouteOffer);
        demands.add(mockValidOffer);
        when(mockCity.getDemandOffers()).thenReturn(demands);

        ArrayList<City> cities = new ArrayList<>();
        cities.add(mockCity);
        when(mockMap.getCities()).thenReturn(cities);

        when(mockPlayer.getMyVehicles()).thenReturn(new ArrayList<>());

        Skin skin = createMockSkin();
        FactoryScreen factoryScreen = new FactoryScreen(skin, mockPlayer, mockFactory, mockMap, mock(Runnable.class));
        factoryScreen.show();

        try {
            Field stageField = factoryScreen.getClass().getDeclaredField("stage");
            stageField.setAccessible(true);
            Stage stage = (Stage) stageField.get(factoryScreen);

            List<TextButton> selectBtns = findAllButtonsByText(stage.getRoot(), "Kiválaszt");
            assertEquals(2, selectBtns.size(), "Hiba: Nem 2 igény jelent meg!");
            assertTrue(selectBtns.get(0).isDisabled(), "Hiba: Az érvénytelen útvonalú igény nincs letiltva!");
            assertFalse(selectBtns.get(1).isDisabled(), "Hiba: Az érvényes igény indokolatlanul le van tiltva!");

            simulateClick(selectBtns.get(1));

            assertNotNull(findLabelByText(factoryScreen, "Nincs megfelelő teherautód."), "Hiba: Nem jelent meg a hiányzó flotta üzenet!");

            io.github.some_example_name.VehicleType.Truck brokenTruck = mock(io.github.some_example_name.VehicleType.Truck.class);
            when(brokenTruck.getFulfillment()).thenReturn(30);
            when(brokenTruck.getCategory()).thenAnswer(inv -> mockValidOffer.getCargoType().getRequiredVehicleCategory());

            io.github.some_example_name.VehicleType.Truck busyTruck = mock(io.github.some_example_name.VehicleType.Truck.class);
            when(busyTruck.getFulfillment()).thenReturn(100);
            when(busyTruck.hasAssignment()).thenReturn(true);
            when(busyTruck.getCategory()).thenAnswer(inv -> mockValidOffer.getCargoType().getRequiredVehicleCategory());

            io.github.some_example_name.VehicleType.Truck perfectTruck = mock(io.github.some_example_name.VehicleType.Truck.class);
            when(perfectTruck.getFulfillment()).thenReturn(100);
            when(perfectTruck.hasAssignment()).thenReturn(false);
            when(perfectTruck.getCategory()).thenAnswer(inv -> mockValidOffer.getCargoType().getRequiredVehicleCategory());

            ArrayList<Vehicle> fleet = new ArrayList<>();
            fleet.add(brokenTruck);
            fleet.add(busyTruck);
            fleet.add(perfectTruck);
            when(mockPlayer.getMyVehicles()).thenReturn(fleet);

            factoryScreen.refreshUI();

            List<TextButton> sendBtns = findAllButtonsByText(stage.getRoot(), "Küldés");
            assertEquals(3, sendBtns.size());
            assertTrue(sendBtns.get(0).isDisabled(), "Hiba: A sérült kamion gombja nincs letiltva!");
            assertTrue(sendBtns.get(1).isDisabled(), "Hiba: A dolgozó kamion gombja nincs letiltva!");

            when(mockMap.buildPathBetween(any(), any())).thenReturn(new ArrayList<>());
            simulateClick(sendBtns.get(2));
            verify(perfectTruck, never()).assignOffer(any(), any());

        } catch (Exception e) {
            fail("Reflection hiba a FactoryScreen negatív tesztben: " + e.getMessage());
        }
    }

    @Test
    public void testFactoryScreenVehicleAssignmentAndRouting() {
        Player mockPlayer = mock(Player.class);
        Factory mockFactory = mock(Factory.class);
        Map mockMap = mock(Map.class);
        City mockCity = mock(City.class);

        when(mockCity.getCityName()).thenReturn("Teszt Város");

        Offer mockOffer = mock(Offer.class, Mockito.RETURNS_DEEP_STUBS);
        when(mockOffer.getState()).thenReturn(OfferState.UNDELIVERED);
        when(mockOffer.getTo()).thenReturn(mockCity);
        when(mockOffer.isRouteValid(mockMap)).thenReturn(true); 
        
        ArrayList<Offer> demands = new ArrayList<>();
        demands.add(mockOffer);
        when(mockCity.getDemandOffers()).thenReturn(demands);
        
        ArrayList<City> cities = new ArrayList<>();
        cities.add(mockCity);
        when(mockMap.getCities()).thenReturn(cities);

        ArrayList<Vector2> validRoute = new ArrayList<>();
        validRoute.add(new Vector2(5, 5));
        when(mockMap.buildPathBetween(any(), any())).thenReturn(validRoute);

        io.github.some_example_name.VehicleType.Truck mockTruck = mock(io.github.some_example_name.VehicleType.Truck.class);
        when(mockTruck.getName()).thenReturn("Teszt Kamion");
        when(mockTruck.getFulfillment()).thenReturn(100);
        when(mockTruck.hasAssignment()).thenReturn(false);
        when(mockTruck.getCategory()).thenAnswer(inv -> mockOffer.getCargoType().getRequiredVehicleCategory());

        ArrayList<Vehicle> fleet = new ArrayList<>();
        fleet.add(mockTruck);
        when(mockPlayer.getMyVehicles()).thenReturn(fleet);

        Skin skin = createMockSkin();
        FactoryScreen factoryScreen = new FactoryScreen(skin, mockPlayer, mockFactory, mockMap, mock(Runnable.class));
        factoryScreen.show();

        try {
            Field stageField = factoryScreen.getClass().getDeclaredField("stage");
            stageField.setAccessible(true);
            Stage stage = (Stage) stageField.get(factoryScreen);

            simulateClick(findAllButtonsByText(stage.getRoot(), "Kiválaszt").get(0));

            List<TextButton> sendBtns = findAllButtonsByText(stage.getRoot(), "Küldés");
            assertFalse(sendBtns.isEmpty(), "Hiba: Nem jelent meg a Küldés gomb!");
            simulateClick(sendBtns.get(0));

            verify(mockMap, times(1)).buildPathBetween(mockFactory, mockCity);
            verify(mockTruck, times(1)).assignOffer(eq(mockOffer), eq(validRoute));

        } catch (Exception e) {
            fail("Reflection hiba a FactoryScreen hozzárendelési tesztben: " + e.getMessage());
        }
    }
   
    // endregion

    // region MAIN.JAVA TESZTEK
    @Test
    public void testMainCreateAndWindowedMode() {
        Application originalApp = Gdx.app;
        Audio originalAudio = Gdx.audio;
        Files originalFiles = Gdx.files;
        Graphics originalGraphics = Gdx.graphics;

        try (
            MockedConstruction<SpriteBatch> mockBatch = Mockito.mockConstruction(SpriteBatch.class);
            MockedConstruction<ShapeRenderer> mockShape = Mockito.mockConstruction(ShapeRenderer.class);
            MockedConstruction<MainMenuScreen> mockMenu = Mockito.mockConstruction(MainMenuScreen.class)
        ) {
            Gdx.app = mock(Application.class);
            Gdx.audio = mock(Audio.class);
            Gdx.files = mock(Files.class);
            Gdx.graphics = mock(Graphics.class);

            // Beállítások mockolása
            Preferences mockPrefs = mock(Preferences.class);
            when(Gdx.app.getPreferences("UrbanFlowSettings")).thenReturn(mockPrefs);
            when(mockPrefs.getFloat("music_volume", 100f)).thenReturn(50f);
            when(mockPrefs.getFloat("max_fps", 60f)).thenReturn(144f);
            when(mockPrefs.getBoolean("fullscreen", false)).thenReturn(false);

            // Audio mockolása
            FileHandle mockMusicFile = mock(FileHandle.class);
            Music mockMusic = mock(Music.class);
            when(Gdx.files.internal("background_music.mp3")).thenReturn(mockMusicFile);
            when(Gdx.audio.newMusic(mockMusicFile)).thenReturn(mockMusic);

            Main main = new Main();
            main.create();

            // Zene ellenőrzése
            verify(mockMusic, times(1)).setLooping(true);
            verify(mockMusic, times(1)).setVolume(0.5f);
            verify(mockMusic, times(1)).play();

            // Grafikai beállítások ellenőrzése
            verify(Gdx.graphics, times(1)).setForegroundFPS(144);
            verify(Gdx.graphics, times(1)).setWindowedMode(1280, 720);
            verify(Gdx.graphics, never()).setFullscreenMode(any());

            // Screen beállítás ellenőrzése
            assertNotNull(main.getScreen(), "Hiba: A create() nem állította be a kezdőképernyőt!");

        } finally {
            Gdx.app = originalApp;
            Gdx.audio = originalAudio;
            Gdx.files = originalFiles;
            Gdx.graphics = originalGraphics;
        }
    }

    @Test
    public void testMainCreateFullscreenMode() {
        Application originalApp = Gdx.app;
        Audio originalAudio = Gdx.audio;
        Files originalFiles = Gdx.files;
        Graphics originalGraphics = Gdx.graphics;

        try (
            MockedConstruction<SpriteBatch> mockBatch = Mockito.mockConstruction(SpriteBatch.class);
            MockedConstruction<ShapeRenderer> mockShape = Mockito.mockConstruction(ShapeRenderer.class);
            MockedConstruction<MainMenuScreen> mockMenu = Mockito.mockConstruction(MainMenuScreen.class)
        ) {
            Gdx.app = mock(Application.class);
            Gdx.audio = mock(Audio.class);
            Gdx.files = mock(Files.class);
            Gdx.graphics = mock(Graphics.class);

            Preferences mockPrefs = mock(Preferences.class);
            when(Gdx.app.getPreferences("UrbanFlowSettings")).thenReturn(mockPrefs);
            when(mockPrefs.getBoolean("fullscreen", false)).thenReturn(true);

            Graphics.DisplayMode mockMode = mock(Graphics.DisplayMode.class);
            when(Gdx.graphics.getDisplayMode()).thenReturn(mockMode);

            Music mockMusic = mock(Music.class);
            when(Gdx.audio.newMusic(any())).thenReturn(mockMusic);

            Main main = new Main();
            main.create();

            verify(Gdx.graphics, times(1)).setFullscreenMode(mockMode);
            verify(Gdx.graphics, never()).setWindowedMode(anyInt(), anyInt());

        } finally {
            Gdx.app = originalApp;
            Gdx.audio = originalAudio;
            Gdx.files = originalFiles;
            Gdx.graphics = originalGraphics;
        }
    }

    @Test
    public void testMainSetMusicVolumeAndDispose() {
        Application originalApp = Gdx.app;
        Audio originalAudio = Gdx.audio;
        Files originalFiles = Gdx.files;
        Graphics originalGraphics = Gdx.graphics;

        try (
            MockedConstruction<SpriteBatch> mockBatch = Mockito.mockConstruction(SpriteBatch.class);
            MockedConstruction<ShapeRenderer> mockShape = Mockito.mockConstruction(ShapeRenderer.class);
            MockedConstruction<MainMenuScreen> mockMenu = Mockito.mockConstruction(MainMenuScreen.class)
        ) {
            Gdx.app = mock(Application.class);
            Gdx.audio = mock(Audio.class);
            Gdx.files = mock(Files.class);
            Gdx.graphics = mock(Graphics.class);
            
            Preferences mockPrefs = mock(Preferences.class);
            when(Gdx.app.getPreferences(anyString())).thenReturn(mockPrefs);

            Music mockMusic = mock(Music.class);
            when(Gdx.audio.newMusic(any())).thenReturn(mockMusic);

            Main main = new Main();
            main.create();

            // Zene módosítása menet közben
            main.setMusicVolume(0.8f);
            verify(mockMusic, times(1)).setVolume(0.8f);

            // Dispose tesztelése
            main.dispose();
            
            assertEquals(1, mockBatch.constructed().size());
            verify(mockBatch.constructed().get(0), times(1)).dispose();
            
            assertEquals(1, mockShape.constructed().size());
            verify(mockShape.constructed().get(0), times(1)).dispose();
            
            verify(mockMusic, times(1)).dispose();

        } finally {
            Gdx.app = originalApp;
            Gdx.audio = originalAudio;
            Gdx.files = originalFiles;
            Gdx.graphics = originalGraphics;
        }
    }
    // endregion

    // region SEGÉDFÜGGVÉNYEK

    /**
     * Végigmászik a megadott képernyő összes grafikus elemén, és megkeresi
     * azt a TextButton-t, aminek a felirata megegyezik a keresettel.
     */
    private TextButton findButtonByText(Object screenObj, String textToFind) {
        try {
            // "Kihackelük" a Stage (Színpad) objektumot a Screenből Reflection segítségével
            java.lang.reflect.Field stageField = screenObj.getClass().getDeclaredField("stage");
            stageField.setAccessible(true);
            Stage stage = (Stage) stageField.get(screenObj);

            return searchGroupForButton(stage.getRoot(), textToFind);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /** Rekurzív kereső a grafikus "fán" belül */
    private TextButton searchGroupForButton(Group group, String text) {
        for (Actor actor : group.getChildren()) {
            if (actor instanceof TextButton) {
                TextButton btn = (TextButton) actor;
                if (btn.getText().toString().equals(text)) {
                    return btn;
                }
            } else if (actor instanceof Group) {
                TextButton found = searchGroupForButton((Group) actor, text);
                if (found != null) return found;
            }
        }
        return null;
    }

    /**
     * Végigmászik a grafikus elemeken, és megkeresi azt a szövegbeviteli mezőt (TextField),
     * aminek a beállított tartalma megegyezik a keresettel.
     */
    private TextField findTextFieldByText(Object screenObj, String textToFind) {
        try {
            java.lang.reflect.Field stageField = screenObj.getClass().getDeclaredField("stage");
            stageField.setAccessible(true);
            Stage stage = (Stage) stageField.get(screenObj);
            return searchGroupForTextField(stage.getRoot(), textToFind);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private TextField searchGroupForTextField(Group group, String text) {
        for (Actor actor : group.getChildren()) {
            if (actor instanceof TextField) {
                TextField tf = (TextField) actor;
                if (tf.getText().equals(text)) {
                    return tf;
                }
            } else if (actor instanceof Group) {
                TextField found = searchGroupForTextField((Group) actor, text);
                if (found != null) return found;
            }
        }
        return null;
    }

    /**
     * Szimulál egy bal egérkattintást a gombon úgy, hogy manuálisan
     * meghívja a ClickListener-t a virtuális környezetben.
     */
    private void simulateClick(Actor actor) {
        for (EventListener listener : actor.getListeners()) {
            if (listener instanceof ClickListener) {
                ((ClickListener) listener).clicked(null, 0, 0);
            }
        }
    }

    /**
     * Végigmászik a grafikus elemeken, és megkeresi azt a szöveget (Label),
     * aminek a felirata megegyezik a keresettel.
     */
    private Label findLabelByText(Object screenObj, String textToFind) {
        try {
            java.lang.reflect.Field stageField;
            try {
                stageField = screenObj.getClass().getDeclaredField("stage");
            } catch (NoSuchFieldException e) {
                stageField = screenObj.getClass().getSuperclass().getDeclaredField("stage");
            }
            stageField.setAccessible(true);
            Stage stage = (Stage) stageField.get(screenObj);
            return searchGroupForLabel(stage.getRoot(), textToFind);
        } catch (Exception e) {
            System.out.println("findLabelByText hiba a következő osztálynál: " + screenObj.getClass().getName());
            return null;
        }
    }

    private Label searchGroupForLabel(Group group, String text) {
        for (Actor actor : group.getChildren()) {
            if (actor instanceof Label) {
                Label lbl = (Label) actor;
                if (lbl.getText().toString().equals(text)) {
                    return lbl;
                }
            } else if (actor instanceof Group) {
                Label found = searchGroupForLabel((Group) actor, text);
                if (found != null) return found;
            }
        }
        return null;
    }

    /**
     * Végigmászik a grafikus "fán", és listába gyűjti AZ ÖSSZES olyan gombot,
     * aminek a felirata megegyezik a keresettel.
     */
    private java.util.List<TextButton> findAllButtonsByText(Group group, String text) {
        java.util.List<TextButton> list = new java.util.ArrayList<>();
        for (Actor actor : group.getChildren()) {
            if (actor instanceof TextButton) {
                TextButton btn = (TextButton) actor;
                if (btn.getText().toString().equals(text)) {
                    list.add(btn);
                }
            } else if (actor instanceof Group) {
                list.addAll(findAllButtonsByText((Group) actor, text));
            }
        }
        return list;
    }

    /**
     * Létrehoz egy "mindenmentes" Skint, amiben benne vannak a kötelező
     * "default" stílusok a Label és TextButton elemekhez.
     */
    private Skin createMockSkin() {
        Skin skin = new Skin();
        com.badlogic.gdx.graphics.g2d.BitmapFont font = new com.badlogic.gdx.graphics.g2d.BitmapFont();
        skin.add("default", font);

        Label.LabelStyle labelStyle = new Label.LabelStyle();
        labelStyle.font = font;
        labelStyle.fontColor = com.badlogic.gdx.graphics.Color.WHITE;
        skin.add("default", labelStyle);

        TextButton.TextButtonStyle btnStyle = new TextButton.TextButtonStyle();
        btnStyle.font = font;
        btnStyle.fontColor = com.badlogic.gdx.graphics.Color.WHITE;
        skin.add("default", btnStyle);

        return skin;
    }
    // endregion
}