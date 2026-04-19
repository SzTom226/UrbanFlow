package io.github.some_example_name;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.StretchViewport;

public class NewGameScreen extends ScreenAdapter {
    private final Main game;
    private Stage stage;
    private Texture background;
    private Skin skin;

    public NewGameScreen(Main game) {
        this.game = game;
        stage = new Stage(new StretchViewport(1280, 720));
        Gdx.input.setInputProcessor(stage);

        // Ugyanazt a hátteret használjuk, hogy egybefüggő élmény legyen
        background = new Texture("main_menu_background.png");
        Image backgroundImage = new Image(background);
        backgroundImage.setFillParent(true);
        stage.addActor(backgroundImage);

        createSkin();

        // Fő táblázat, ami mindent középre igazít
        Table rootTable = new Table();
        rootTable.setFillParent(true);

        Table borderTable = new Table();
        borderTable.setBackground(skin.newDrawable("black_pixel"));
        borderTable.pad(4); // Ez határozza meg a keret vastagságát (pl. 4 pixel)

        // --- Az "Ablak" (egy belső szürke táblázat) létrehozása ---
        Table dialogTable = new Table();
        // Szürke háttér beállítása az ablaknak
        dialogTable.setBackground(skin.newDrawable("white_pixel", Color.valueOf("#aaaaaa")));
        dialogTable.pad(30); // Belső margó

        // Cím
        Label titleLabel = new Label("ÚJ JÁTÉK", skin);
        dialogTable.add(titleLabel).colspan(2).center().padBottom(30).row();

        // 1. Sor: Játékos / Játék neve
        Label nameLabel = new Label("Játék neve:", skin);
        TextField nameField = new TextField("Urban Flow Vállalat", skin);
        dialogTable.add(nameLabel).right().padRight(20).padBottom(20);
        dialogTable.add(nameField).width(300).height(40).padBottom(20).row();

        // 2. Sor: Kezdőtőke
        Label moneyLabel = new Label("Kezdötöke:", skin);
        TextField moneyField = new TextField("10000", skin);
        dialogTable.add(moneyLabel).right().padRight(20).padBottom(30);
        dialogTable.add(moneyField).width(300).height(40).padBottom(30).row();

        // --- Alsó gombok sorának létrehozása ---
        Table buttonTable = new Table();
        TextButton btnStart = new TextButton("ÚJ JÁTÉK INDÍTÁSA", skin);
        TextButton btnBack = new TextButton("KILÉPÉS A FÖMENÜBE", skin);

        buttonTable.add(btnStart).width(250).height(50).padRight(20);
        buttonTable.add(btnBack).width(250).height(50);

        dialogTable.add(buttonTable).colspan(2).center().row();

        borderTable.add(dialogTable);

        // Hozzáadjuk a párbeszédablakot a fő táblázathoz
        rootTable.add(borderTable);
        stage.addActor(rootTable);

        // --- Eseménykezelők ---
        btnStart.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                String playerName = nameField.getText().trim();
                if (playerName.isEmpty()) {
                    playerName = "Player 1";
                }

                // A kezdőtőkét a mezőből olvassuk, hibás inputnál visszaállunk alapértékre.
                int initialMoney = 10000;
                try {
                    initialMoney = Integer.parseInt(moneyField.getText().trim());
                } catch (NumberFormatException ignored) {
                    initialMoney = 10000;
                }
                // Negatív kezdőtőke helyett 0-t használunk.
                if (initialMoney < 0) {
                    initialMoney = 0;
                }

                // Egyedi mentési fájlnév generálása
                int i = 1;
                while (Gdx.files.local("saves/save_" + i + ".json").exists()) {
                    i++;
                }
                String saveName = "save_" + i + ".json";

                //Játék indítása a Main-ben már létező batch és shapeRenderer használatával
                Game2 game2 = new Game2(game.batch, game.shapeRenderer, playerName, initialMoney, saveName);
                game2.saveGame(); //Azonnali mentés az induláskor
                game.setScreen(new GameScreen(game, game2)); // Tényleges játék indítása
            }
        });

        btnBack.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new MainMenuScreen(game)); // Vissza a főmenübe
            }
        });
    }

    private void createSkin() {
        skin = new Skin();
        
        BitmapFont defaultFont = new BitmapFont();
        defaultFont.getData().setScale(1.5f);
        skin.add("default", defaultFont);

        // Alap textúrák generálása a Skin-hez (egy fehér és egy világosszürke pixel)
        Pixmap pixmapWhite = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmapWhite.setColor(Color.WHITE);
        pixmapWhite.fill();
        skin.add("white_pixel", new Texture(pixmapWhite));
        
        Pixmap pixmapGray = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmapGray.setColor(Color.LIGHT_GRAY);
        pixmapGray.fill();
        skin.add("gray_pixel", new Texture(pixmapGray));

        Pixmap pixmapBlack = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmapBlack.setColor(Color.BLACK);
        pixmapBlack.fill();
        skin.add("black_pixel", new Texture(pixmapBlack));
        
        pixmapWhite.dispose();
        pixmapGray.dispose();
        pixmapBlack.dispose();

        // Label Stílus (Szövegek)
        Label.LabelStyle labelStyle = new Label.LabelStyle();
        labelStyle.font = skin.getFont("default");
        labelStyle.fontColor = Color.BLACK;
        skin.add("default", labelStyle);

        // TextField Stílus (Beviteli mezők)
        TextField.TextFieldStyle textFieldStyle = new TextField.TextFieldStyle();
        textFieldStyle.font = skin.getFont("default");
        textFieldStyle.fontColor = Color.BLACK;
        textFieldStyle.background = skin.newDrawable("white_pixel", Color.WHITE);
        textFieldStyle.cursor = skin.newDrawable("white_pixel", Color.BLACK); // Fekete kurzor
        textFieldStyle.selection = skin.newDrawable("gray_pixel", Color.GRAY); // Kijelölés színe
        skin.add("default", textFieldStyle);

        // Gomb Stílus
        TextButton.TextButtonStyle textButtonStyle = new TextButton.TextButtonStyle();
        //textButtonStyle.up = skin.newDrawable("gray_pixel", Color.valueOf("#dddddd"));
        textButtonStyle.up = skin.newDrawable("white_pixel", Color.GRAY);
        //textButtonStyle.down = skin.newDrawable("gray_pixel", Color.valueOf("#999999"));
        textButtonStyle.down = skin.newDrawable("white_pixel", Color.DARK_GRAY);
        textButtonStyle.font = skin.getFont("default");
        textButtonStyle.fontColor = Color.BLACK;
        skin.add("default", textButtonStyle);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stage.act(Math.min(Gdx.graphics.getDeltaTime(), 1 / 30f));
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void dispose() {
        stage.dispose();
        background.dispose();
        skin.dispose();
    }
}