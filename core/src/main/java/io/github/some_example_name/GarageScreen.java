package io.github.some_example_name;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

public class GarageScreen {
    private Stage stage;
    private Skin skin;
    private boolean visible = false;
    private Runnable onClose;

    public GarageScreen(Skin skin, Runnable onClose) {
        this.skin = skin;
        this.onClose = onClose;
        this.stage = new Stage(new ScreenViewport());

        // Egy félig áttetsző fekete háttér létrehozása
        Table root = new Table();
        root.setFillParent(true);
        
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(0, 0, 0, 0.8f); // 80% sötétítés
        pixmap.fill();
        root.setBackground(new TextureRegionDrawable(new TextureRegion(new Texture(pixmap))));
        pixmap.dispose();

        // Tartalom összeállítása
        Label title = new Label("GARAZS - BUSZOK VASARLASA", skin);
        title.setFontScale(2f);
        root.add(title).padBottom(50).row();

        Label instruction = new Label("Nyomj ESC-et a kilepeshez", skin);
        root.add(instruction).padBottom(20).row();

        // Ide jöhetnek majd a busz vásárló gombok...
        // root.add(new TextButton("Busz vétel (5000$)", skin)).size(200, 50);

        stage.addActor(root);
    }

    public void update() {
        if (!visible) return;

        // ESC figyelése a kilépéshez
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            hide();
        }
    }

    public void render() {
        if (!visible) return;
        stage.act();
        stage.draw();
    }

    public void show() {
        visible = true;
        // Amikor megnyílik a garázs, az inputot ide irányítjuk
        Gdx.input.setInputProcessor(stage);
    }

    public void hide() {
        visible = false;
        if (onClose != null) onClose.run();
    }

    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    public boolean isVisible() { return visible; }
    public Stage getStage() { return stage; }
}