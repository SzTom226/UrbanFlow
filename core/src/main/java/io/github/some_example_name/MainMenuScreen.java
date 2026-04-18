package io.github.some_example_name;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
//import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.utils.viewport.StretchViewport;

public class MainMenuScreen extends ScreenAdapter {
    private final Main game;
    private Stage stage;
    private Texture background;
    private Texture logoTexture;
    private Skin skin;

    public MainMenuScreen(Main game) {
        this.game = game;
        stage = new Stage(new StretchViewport(1280, 720));
        Gdx.input.setInputProcessor(stage); // A felület figyeli az egérkattintásokat

        background = new Texture("main_menu_background.png");
        logoTexture = new Texture("Urban_Flow_logo_edited.png");

        // --- ÚJ RÉSZ: Háttérkép hozzáadása a Stage-hez ---
        Image backgroundImage = new Image(background);
        backgroundImage.setFillParent(true); // Ez mondja meg, hogy töltse ki a teljes képernyőt
        stage.addActor(backgroundImage); // Ezt mindenképp a rootTable hozzáadása ELŐTT tedd be!

        createBasicSkin(); // Létrehozunk egy egyszerű stílust a gomboknak

        // UI elrendezés (Table)
        //1. Fő táblázat, ami kitölti az ablakot
        Table rootTable = new Table();
        rootTable.setFillParent(true);

        Image logoImage = new Image(logoTexture);

        //3. Belső táblázat csak a gomboknak
        Table buttonTable = new Table();

        TextButton btnNewGame = new TextButton("ÚJ JÁTÉK", skin);
        TextButton btnLoadGame = new TextButton("BETÖLTÉS", skin);
        TextButton btnSettings = new TextButton("BEÁLLÍTÁS", skin);
        TextButton btnExit = new TextButton("KILÉPÉS", skin);

        // Gombok hozzáadása a belső táblázathoz
        buttonTable.add(btnNewGame).width(300).height(80).padBottom(40).row();
        buttonTable.add(btnLoadGame).width(300).height(80).padBottom(40).row();
        buttonTable.add(btnSettings).width(300).height(80).padBottom(40).row();
        buttonTable.add(btnExit).width(300).height(80).row();

        // Az elemek hozzáadása a fő táblázathoz: logó balra, gombok jobbra
        rootTable.add(logoImage).size(800, 450).center().padLeft(10);
        rootTable.add(buttonTable).expandY().right().padRight(10);

        stage.addActor(rootTable);

        // Kattintás esemény az "Új játék" gombra
        btnNewGame.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new NewGameScreen(game)); // Átváltunk az Új játék ablakra
            }
        });

        // Kattintás esemény a "Betöltés" gombra
        btnLoadGame.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new LoadGameScreen(game));
            }
        });

        // Kattintás esemény a "Beállítások" gombra
        btnSettings.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new SettingsScreen(game));
            }
        });

        // Kattintás esemény a "Kilépés" gombra
        btnExit.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                Gdx.app.exit();
            }
        });
    }

    // Egy egyszerű stílus generálása a gomboknak
    private void createBasicSkin() {
        skin = new Skin();
        
        BitmapFont defaultFont = new BitmapFont();
        defaultFont.getData().setScale(1.5f);
        skin.add("default", defaultFont);

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.LIGHT_GRAY);
        pixmap.fill();
        skin.add("background", new Texture(pixmap));
        pixmap.dispose();

        TextButton.TextButtonStyle textButtonStyle = new TextButton.TextButtonStyle();
        textButtonStyle.up = skin.newDrawable("background", Color.valueOf("#cccccc"));
        textButtonStyle.down = skin.newDrawable("background", Color.valueOf("#999999"));
        textButtonStyle.font = skin.getFont("default");
        textButtonStyle.fontColor = Color.BLACK;
        skin.add("default", textButtonStyle);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // game.batch.begin();
        // // Háttérkép méretezése az ablakhoz
        // game.batch.draw(background, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        // game.batch.end();

        stage.act(Math.min(Gdx.graphics.getDeltaTime(), 1 / 30f));
        stage.draw(); // Gombok kirajzolása
    }

    @Override
    public void resize(int width, int height) {
        // Ez mondja meg a Színpadnak (Stage) és az elrendezésnek (Table), 
        // hogy frissítsék magukat az új ablakmérethez.
        // A 'true' paraméter gondoskodik róla, hogy a kamera középen maradjon.
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void dispose() {
        stage.dispose();
        background.dispose();
        logoTexture.dispose();
        skin.dispose();
    }
}