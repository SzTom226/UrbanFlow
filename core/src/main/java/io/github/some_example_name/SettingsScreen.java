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
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.StretchViewport;

public class SettingsScreen extends ScreenAdapter {
    private final Main game;
    private Stage stage;
    private Texture background;
    private Skin skin;

    public SettingsScreen(Main game) {
        this.game = game;
        stage = new Stage(new StretchViewport(1280, 720));
        Gdx.input.setInputProcessor(stage);

        background = new Texture("main_menu_background.png");
        Image backgroundImage = new Image(background);
        backgroundImage.setFillParent(true);
        stage.addActor(backgroundImage);

        createSkin();

        Table rootTable = new Table();
        rootTable.setFillParent(true);

        Table borderTable = new Table();
        borderTable.setBackground(skin.newDrawable("black_pixel"));
        borderTable.pad(4);

        Table dialogTable = new Table();
        dialogTable.setBackground(skin.newDrawable("white_pixel", Color.valueOf("#aaaaaa")));
        dialogTable.pad(40);

        Label titleLabel = new Label("BEÁLLÍTÁS", skin, "title");
        Label underConstructionLabel = new Label("FEJLESZTÉS ALATT!", skin, "warning");
        TextButton btnBack = new TextButton("KILÉPÉS A FÖMENÜBE", skin);

        dialogTable.add(titleLabel).center().padBottom(30).row();
        dialogTable.add(underConstructionLabel).center().padBottom(40).row();
        dialogTable.add(btnBack).width(300).height(55).center().row();

        borderTable.add(dialogTable);
        rootTable.add(borderTable);
        stage.addActor(rootTable);

        btnBack.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new MainMenuScreen(game));
            }
        });
    }

    private void createSkin() {
        skin = new Skin();

        BitmapFont defaultFont = new BitmapFont();
        defaultFont.getData().setScale(1.5f);
        skin.add("default", defaultFont);

        BitmapFont titleFont = new BitmapFont();
        titleFont.getData().setScale(2.5f);
        skin.add("title-font", titleFont);

        BitmapFont warningFont = new BitmapFont();
        warningFont.getData().setScale(3.0f);
        skin.add("warning-font", warningFont);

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

        Label.LabelStyle labelStyle = new Label.LabelStyle();
        labelStyle.font = skin.getFont("default");
        labelStyle.fontColor = Color.BLACK;
        skin.add("default", labelStyle);

        Label.LabelStyle titleStyle = new Label.LabelStyle();
        titleStyle.font = skin.getFont("title-font");
        titleStyle.fontColor = Color.BLACK;
        skin.add("title", titleStyle);

        Label.LabelStyle warningStyle = new Label.LabelStyle();
        warningStyle.font = skin.getFont("warning-font");
        warningStyle.fontColor = Color.valueOf("#7f1111");
        skin.add("warning", warningStyle);

        TextButton.TextButtonStyle textButtonStyle = new TextButton.TextButtonStyle();
        textButtonStyle.up = skin.newDrawable("white_pixel", Color.GRAY);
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