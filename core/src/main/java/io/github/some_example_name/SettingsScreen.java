package io.github.some_example_name;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Graphics.DisplayMode;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.CheckBox;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Slider;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;

public class SettingsScreen extends ScreenAdapter {
    private final Main game;
    private Stage stage;
    private Texture background;
    private Skin skin;
    private Preferences prefs;

    // UI Elemek
    private Slider musicSlider;
    private Label musicValueLabel;
    private CheckBox fullscreenCheckbox;
    private Slider fpsSlider;
    private Label fpsValueLabel;

    public SettingsScreen(Main game) {
        this.game = game;
        stage = new Stage(new StretchViewport(1280, 720));
        Gdx.input.setInputProcessor(stage);

        // Preferenciák betöltése
        this.prefs = Gdx.app.getPreferences("UrbanFlowSettings");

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

        Label titleLabel = new Label("BEÁLLÍTÁSOK", skin, "title");
        dialogTable.add(titleLabel).colspan(3).center().padBottom(40).row();

        // --- BEÁLLÍTÁSOK TARTALMA ---

        // Zene hangereje
        dialogTable.add(new Label("Zene hangereje:", skin, "default")).left().padRight(20).padBottom(30);
        musicSlider = new Slider(0, 100, 1, false, skin);
        musicValueLabel = new Label("100%", skin, "default");
        dialogTable.add(musicSlider).width(200).padBottom(30).padRight(15);
        dialogTable.add(musicValueLabel).width(50).padBottom(30).row();
        
        // Teljes képernyő checkbox
        fullscreenCheckbox = new CheckBox(" Teljes kepernyos mod (Fullscreen)", skin);
        dialogTable.add(fullscreenCheckbox).colspan(3).left().padBottom(30).row();

        // Max FPS beállítás (Csúszka, ami csak 30-ra és 60-ra ugrik)
        dialogTable.add(new Label("Max FPS:", skin, "default")).left().padRight(20).padBottom(40);
        fpsSlider = new Slider(30, 60, 30, false, skin); // Min 30, Max 60, Lépés 30
        fpsValueLabel = new Label("60", skin, "default");
        dialogTable.add(fpsSlider).width(200).padBottom(40).padRight(15);
        dialogTable.add(fpsValueLabel).width(50).padBottom(40).row();

        // --- ALSÓ GOMBOK ---
        Table buttonTable = new Table();
        TextButton btnDefault = new TextButton("ALAPÉRTELMEZETT", skin);
        TextButton btnSave = new TextButton("MENTÉS", skin);
        TextButton btnBack = new TextButton("KILÉPÉS", skin);

        buttonTable.add(btnDefault).width(200).height(50).padRight(15);
        buttonTable.add(btnSave).width(200).height(50).padRight(15);
        buttonTable.add(btnBack).width(200).height(50);

        dialogTable.add(buttonTable).colspan(3).center().row();

        borderTable.add(dialogTable);
        rootTable.add(borderTable);
        stage.addActor(rootTable);

        // --- ESEMÉNYKEZELŐK ---

        musicSlider.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                musicValueLabel.setText((int)musicSlider.getValue() + "%");
                // Valós idejű hangerő állítás a Main osztályon keresztül (0.0 és 1.0 közötti érték)
                game.setMusicVolume(musicSlider.getValue() / 100f);
            }
        });
        
        fpsSlider.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                fpsValueLabel.setText((int)fpsSlider.getValue() + "");
            }
        });

        // 1. Gomb: Alapértelmezett visszaállítása
        btnDefault.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                musicSlider.setValue(100);
                fullscreenCheckbox.setChecked(false);
                fpsSlider.setValue(60);
            }
        });

        // 2. Gomb: Beállítások mentése
        btnSave.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                saveSettings();
                applySettings(); 
            }
        });

        // 3. Gomb: Kilépés
        btnBack.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new MainMenuScreen(game));
            }
        });

        // Mentett értékek betöltése indításkor
        loadSettings();
    }

    private void loadSettings() {
        musicSlider.setValue(prefs.getFloat("music_volume", 100f));
        fullscreenCheckbox.setChecked(prefs.getBoolean("fullscreen", false));
        fpsSlider.setValue(prefs.getFloat("max_fps", 60f));
        
        musicValueLabel.setText((int)musicSlider.getValue() + "%");
        fpsValueLabel.setText((int)fpsSlider.getValue() + "");
    }

    private void saveSettings() {
        prefs.putFloat("music_volume", musicSlider.getValue());
        prefs.putBoolean("fullscreen", fullscreenCheckbox.isChecked());
        prefs.putFloat("max_fps", fpsSlider.getValue());
        prefs.flush(); 
        System.out.println("Beallitasok elmentve!");
    }

    private void applySettings() {
        // Teljes képernyő alkalmazása (natív felbontással a stabilitásért)
        if (fullscreenCheckbox.isChecked()) {
            DisplayMode currentMode = Gdx.graphics.getDisplayMode();
            Gdx.graphics.setFullscreenMode(currentMode);
        } else {
            Gdx.graphics.setWindowedMode(1280, 720); 
        }

        // FPS beállítása
        Gdx.graphics.setForegroundFPS((int)fpsSlider.getValue());
    }

    private void createSkin() {
        skin = new Skin();

        BitmapFont defaultFont = new BitmapFont();
        defaultFont.getData().setScale(1.2f);
        skin.add("default", defaultFont);

        BitmapFont titleFont = new BitmapFont();
        titleFont.getData().setScale(2.5f);
        skin.add("title-font", titleFont);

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
        
        Pixmap pixmapDark = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmapDark.setColor(Color.DARK_GRAY);
        pixmapDark.fill();
        skin.add("dark_gray_pixel", new Texture(pixmapDark));

        pixmapWhite.dispose();
        pixmapGray.dispose();
        pixmapBlack.dispose();
        pixmapDark.dispose();

        Label.LabelStyle labelStyle = new Label.LabelStyle();
        labelStyle.font = skin.getFont("default");
        labelStyle.fontColor = Color.BLACK;
        skin.add("default", labelStyle);

        Label.LabelStyle titleStyle = new Label.LabelStyle();
        titleStyle.font = skin.getFont("title-font");
        titleStyle.fontColor = Color.BLACK;
        skin.add("title", titleStyle);

        TextButton.TextButtonStyle textButtonStyle = new TextButton.TextButtonStyle();
        textButtonStyle.up = skin.newDrawable("white_pixel", Color.GRAY);
        textButtonStyle.down = skin.newDrawable("white_pixel", Color.DARK_GRAY);
        textButtonStyle.font = skin.getFont("default");
        textButtonStyle.fontColor = Color.BLACK;
        skin.add("default", textButtonStyle);
        
        // Slider stílus
        Slider.SliderStyle sliderStyle = new Slider.SliderStyle();
        Drawable sliderBg = skin.newDrawable("dark_gray_pixel");
        sliderBg.setMinHeight(8); 
        sliderStyle.background = sliderBg; 
        
        Drawable sliderKnob = skin.newDrawable("white_pixel");
        sliderKnob.setMinWidth(15); 
        sliderKnob.setMinHeight(25); 
        sliderStyle.knob = sliderKnob;
        skin.add("default-horizontal", sliderStyle);

        // CheckBox stílus
        CheckBox.CheckBoxStyle checkStyle = new CheckBox.CheckBoxStyle();
        Drawable cbOff = skin.newDrawable("dark_gray_pixel");
        cbOff.setMinWidth(24);
        cbOff.setMinHeight(24);
        checkStyle.checkboxOff = cbOff;
        
        Drawable cbOn = skin.newDrawable("white_pixel");
        cbOn.setMinWidth(24);
        cbOn.setMinHeight(24);
        checkStyle.checkboxOn = cbOn; 
        
        checkStyle.font = skin.getFont("default");
        checkStyle.fontColor = Color.BLACK;
        skin.add("default", checkStyle);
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