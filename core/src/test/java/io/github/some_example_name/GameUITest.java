package io.github.some_example_name;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.backends.headless.HeadlessApplication;
import com.badlogic.gdx.backends.headless.HeadlessApplicationConfiguration;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.EventListener;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

import java.nio.IntBuffer;

/**
 * A grafikus felületek (UI) automatizált tesztelése Headless (képernyő nélküli) módban.
 */
public class GameUITest {
    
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

    // ================= SEGÉDFÜGGVÉNYEK ================= //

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
}