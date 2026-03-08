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
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

public class MainMenuScreen extends ScreenAdapter {
    private final Main game;
    private Stage stage;
    private Texture background;
    private Skin skin;

    public MainMenuScreen(Main game) {
        this.game = game;
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage); // A felület figyeli az egérkattintásokat

        // Háttérkép betöltése (todo: cseréljétek a megfelelő fájlnévre)
        background = new Texture("menu_bg.jpg");

        createBasicSkin(); // Létrehozunk egy egyszerű stílust a gomboknak

        // UI elrendezés (Table)
        Table table = new Table();
        table.setFillParent(true);
        table.right().padRight(50);

        TextButton btnNewGame = new TextButton("UJ JATEK", skin);
        TextButton btnLoadGame = new TextButton("BETOLTES", skin);
        TextButton btnSettings = new TextButton("BEALLITAS", skin);
        TextButton btnExit = new TextButton("KILEPES", skin);

        // Gombok hozzáadása a táblázathoz némi térközzel
        table.add(btnNewGame).width(200).height(50).padBottom(20).row();
        table.add(btnLoadGame).width(200).height(50).padBottom(20).row();
        table.add(btnSettings).width(200).height(50).padBottom(20).row();
        table.add(btnExit).width(200).height(50).row();

        stage.addActor(table);

        // Kattintás esemény az "Új játék" gombra
        btnNewGame.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new GameScreen(game)); // Átváltunk a játéktérre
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
        skin.add("default", new BitmapFont());

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.LIGHT_GRAY);
        pixmap.fill();
        skin.add("background", new Texture(pixmap));
        pixmap.dispose();

        TextButton.TextButtonStyle textButtonStyle = new TextButton.TextButtonStyle();
        textButtonStyle.up = skin.newDrawable("background", Color.GRAY);
        textButtonStyle.down = skin.newDrawable("background", Color.DARK_GRAY);
        textButtonStyle.font = skin.getFont("default");
        skin.add("default", textButtonStyle);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        game.batch.begin();
        // Háttérkép méretezése az ablakhoz
        game.batch.draw(background, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        game.batch.end();

        stage.act(Math.min(Gdx.graphics.getDeltaTime(), 1 / 30f));
        stage.draw(); // Gombok kirajzolása
    }

    @Override
    public void dispose() {
        stage.dispose();
        background.dispose();
        skin.dispose();
    }
}