package io.github.some_example_name;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Graphics.DisplayMode;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.CheckBox;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Slider;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.ImageButton;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.viewport.StretchViewport;

import io.github.some_example_name.VehicleType.Vehicle;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Hud {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy.MM.dd");

    public enum ActiveModel {
        NONE,
        DEVELOPMENT,
        NOTES,
        PAUSE,
        PAUSE_CLICKED,
        SETTINGS,
        CONFIRM_EXIT
    }

    private final Stage stage;
    private final Skin skin;
    private final Player player;
    private final Runnable onMainMenuClick;
    private final Runnable onPauseRequested;
    private final Runnable onResumeRequested;
    private final Runnable onUndoRequested;
    private final Runnable onRedoRequested;
    private final Label moneyLabel;
    private final Label dateLabel;
    private final Label speedLabel;
    private final Label modalTitleLabel;
    private final Label modalContentLabel;
    
    // Táblázatok a felugró ablak dinamikus tartalmához
    private final Table dialogTable;
    private final Table pauseActionTable;
    private final Table pauseInfoTable;
    private final Table devActionTable;
    private final Table settingsTable;
    private final Table settingsActionTable;

    // Táblázat és változók a megerősítő ablakhoz
    private final Table confirmTable;
    private final Label confirmMessageLabel;
    private Runnable pendingExitAction; // Eltárolja a futtatandó parancsot (pl. kilépés)
    private ActiveModel previousModel = ActiveModel.NONE; // Visszalépéshez

    // Címkék a szünet menü adataihoz
    private final Label pauseNameLabel;
    private final Label pauseMoneyLabel;
    private final Label pauseDateLabel;
    
    private final Table modalOverlay;
    private final Table modalRoot;
    private final Table bottomHud;
    private final Label fpsLabel;
    private boolean modalVisible;
    private ActiveModel activeModel;
    private boolean paused;
    private boolean wasPausedBeforeModal = false;

    private final Runnable onPencilClick;
    private boolean placementActive = false;

    private final Table graphTable;
    private final Table graphLeftLabels;
    private final Table graphBottomLabels;
    private final Image graphImage;
    private final Label graphInfoLabel;
    private final List<Integer> moneyHistory;
    private final List<LocalDate> moneyDateHistory;
    private LocalDate lastWeeklySnapshotDate;
    private Texture graphTexture;

    private static final int GRAPH_LEFT_MARGIN = 60;
    private static final int GRAPH_RIGHT_MARGIN = 20;
    private static final int GRAPH_BOTTOM_MARGIN = 50;
    private static final int GRAPH_TOP_MARGIN = 20;
    private static final int GRAPH_WIDTH = 560;
    private static final int GRAPH_HEIGHT = 320;
    private static final int GRAPH_POINT_RADIUS = 5;

    private static final float DAY_INTERVAL = 10.0f;
    private LocalDate gameDate;
    private float timeAccumulator = 0;
    private float gameSpeedMultiplier = 1.0f;

    // Beállítások UI elemek
    private Preferences prefs;
    private Slider musicSlider;
    private Label musicValueLabel;
    private CheckBox fullscreenCheckbox;
    private Slider fpsSlider;
    private Label fpsValueLabel;

    private boolean escConsumed = false;

    private final Table gameOverOverlay;
    private final Label gameOverLabel;

    public Hud(
        float width,
        float height,
        Player player,
        Runnable onMainMenuClick,
        Runnable onPauseRequested,
        Runnable onResumeRequested,
        Runnable onUndoRequested,
        Runnable onRedoRequested,
        Runnable onPencilClick,
        Runnable onSaveRequested
    ) {
        this.player = player;
        this.onMainMenuClick = onMainMenuClick;
        this.onPauseRequested = onPauseRequested;
        this.onResumeRequested = onResumeRequested;
        this.onUndoRequested = onUndoRequested;
        this.onRedoRequested = onRedoRequested;
        this.onPencilClick = onPencilClick;
        this.gameDate = LocalDate.now();
        
        stage = new Stage(new StretchViewport(width, height));
        Gdx.input.setInputProcessor(stage);
        skin = new Skin();

        // Mentések betöltéséhez
        this.prefs = Gdx.app.getPreferences("UrbanFlowSettings");

        // --- STÍLUSOK LÉTREHOZÁSA ---
        BitmapFont defaultFont = new BitmapFont();
        defaultFont.getData().setScale(1.0f);
        skin.add("default", defaultFont);
        
        BitmapFont modalTextFont = new BitmapFont();
        modalTextFont.getData().setScale(1.2f);
        skin.add("modal-text-font", modalTextFont);

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        skin.add("white", new Texture(pixmap));
        pixmap.dispose();

        Pixmap pixmapDark = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmapDark.setColor(Color.DARK_GRAY);
        pixmapDark.fill();
        skin.add("dark_gray_pixel", new Texture(pixmapDark));
        pixmapDark.dispose();

        Label.LabelStyle labelStyle = new Label.LabelStyle();
        labelStyle.font = skin.getFont("default");
        labelStyle.fontColor = Color.WHITE;
        skin.add("default", labelStyle);
        
        Label.LabelStyle modalTextStyle = new Label.LabelStyle();
        modalTextStyle.font = skin.getFont("modal-text-font");
        modalTextStyle.fontColor = Color.BLACK;
        skin.add("modal-text", modalTextStyle);

        Label.LabelStyle gameOverTitleStyle = new Label.LabelStyle();
        BitmapFont gameOverFont = new BitmapFont();
        gameOverFont.getData().setScale(2.0f);
        gameOverTitleStyle.font = gameOverFont;
        gameOverTitleStyle.fontColor = Color.RED;
        skin.add("game-over-title", gameOverTitleStyle);

        TextButton.TextButtonStyle btnStyle = new TextButton.TextButtonStyle();
        btnStyle.up = skin.newDrawable("white", Color.valueOf("#EEEEEE"));
        btnStyle.down = skin.newDrawable("white", Color.valueOf("#CCCCCC"));
        btnStyle.over = skin.newDrawable("white", Color.valueOf("#DDDDDD"));
        btnStyle.font = skin.getFont("default");
        btnStyle.fontColor = Color.BLACK;
        skin.add("default", btnStyle);

        Label.LabelStyle modalLabelStyle = new Label.LabelStyle();
        BitmapFont modalFont = new BitmapFont();
        modalFont.getData().setScale(2.6f);
        modalLabelStyle.font = modalFont;
        modalLabelStyle.fontColor = Color.valueOf("#7f1111");
        skin.add("modal-warning", modalLabelStyle);

        Label.LabelStyle modalTitleStyle = new Label.LabelStyle();
        BitmapFont modalTitleFont = new BitmapFont();
        modalTitleFont.getData().setScale(2.0f);
        modalTitleStyle.font = modalTitleFont;
        modalTitleStyle.fontColor = Color.BLACK;
        skin.add("modal-title", modalTitleStyle);

        // Csúszka és Checkbox stílusok a beállításokhoz
        Slider.SliderStyle sliderStyle = new Slider.SliderStyle();
        Drawable sliderBg = skin.newDrawable("dark_gray_pixel");
        sliderBg.setMinHeight(8); 
        sliderStyle.background = sliderBg; 
        Drawable sliderKnob = skin.newDrawable("white");
        sliderKnob.setMinWidth(15); 
        sliderKnob.setMinHeight(25); 
        sliderStyle.knob = sliderKnob;
        skin.add("default-horizontal", sliderStyle);

        CheckBox.CheckBoxStyle checkStyle = new CheckBox.CheckBoxStyle();
        Drawable cbOff = skin.newDrawable("dark_gray_pixel");
        cbOff.setMinWidth(24); cbOff.setMinHeight(24);
        checkStyle.checkboxOff = cbOff;
        Drawable cbOn = skin.newDrawable("white");
        cbOn.setMinWidth(24); cbOn.setMinHeight(24);
        checkStyle.checkboxOn = cbOn; 
        checkStyle.font = skin.getFont("modal-text-font");
        checkStyle.fontColor = Color.BLACK;
        skin.add("default", checkStyle);

        // --- ScrollPane stílus ---
        ScrollPane.ScrollPaneStyle scrollStyle = new ScrollPane.ScrollPaneStyle();
        scrollStyle.background = skin.newDrawable("white", 0.2f, 0.2f, 0.2f, 1.0f);
        scrollStyle.corner = skin.newDrawable("white", Color.DARK_GRAY);
        skin.add("default", scrollStyle);

        // --- FPS Számláló ---
        Label.LabelStyle fpsStyle = new Label.LabelStyle();
        fpsStyle.font = skin.getFont("default");
        fpsStyle.fontColor = Color.WHITE;
        fpsLabel = new Label("FPS: 60", fpsStyle);
        fpsLabel.setFontScale(1.5f);

        Table topHud = new Table();
        topHud.setFillParent(true);
        topHud.top().left();
        topHud.add(fpsLabel).pad(15);
        stage.addActor(topHud);

        // --- Alsó HUD tábla ---
        bottomHud = new Table();
        bottomHud.setPosition(0, 0);
        bottomHud.setWidth(width);
        bottomHud.setHeight(175); 
        bottomHud.bottom().left();
        bottomHud.pad(8);
        bottomHud.setBackground(skin.newDrawable("white", 0.4f, 0.4f, 0.4f, 1.0f));

        Image logo = new Image(new Texture(Gdx.files.internal("Urban_Flow_logo_edited.png")));
        moneyLabel = new Label("Töke: " + player.getMoney() + " HUF", skin);
        dateLabel = new Label("Dátum: " + getCurrentDateString(), skin);
        speedLabel = new Label("Sebesség: 1x", skin);

        ImageButton btnUndo = createImageButton(loadIcon("undo.png"), "↶");
        ImageButton btnRedo = createImageButton(loadIcon("redo.png"), "↷");
        ImageButton btnGarbage = createImageButton(loadIcon("garbage.png"), "🗑");
        ImageButton btnPencil = createImageButton(loadIcon("pencil.png"), "✏");
        ImageButton btnNotepad = createImageButton(loadIcon("notepad.png"), "📝");
        ImageButton btnGraph = createImageButton(loadIcon("graph.png"), "📈");

        ImageButton btnPause = createImageButton(loadIcon("pause.png"), "||");
        ImageButton btnPlay = createImageButton(loadIcon("start.png"), ">");
        ImageButton btnDoubleSpeed = createImageButton(loadIcon("double_spped.png"), ">>");
        ImageButton btnQuadSpeed = createImageButton(loadIcon("quadruple_speed.png"), ">>>"); 

        TextButton btnSave = new TextButton("MENTÉS", skin);
        TextButton btnSettings = new TextButton("BEÁLLÍTÁS", skin);
        TextButton btnMainMenu = new TextButton("KILÉPÉS A FÖMENÜBE", skin);
        TextButton btnExit = new TextButton("KILÉPÉS A JÁTÉKBÓL", skin);

        Table row1 = new Table(); 
        row1.left();
        row1.add(moneyLabel).padRight(15);
        row1.add(btnUndo).size(64,48).pad(0).padRight(2);
        row1.add(btnRedo).size(64,48).pad(0).padRight(2);
        row1.add(btnGarbage).size(64,48).pad(0).padRight(2);
        row1.add(btnPencil).size(64,48).pad(0).padRight(2);
        row1.add(btnNotepad).size(64,48).pad(0).padRight(2);
        row1.add(btnGraph).size(64,48).pad(0).padRight(15);
        row1.add(btnSave).width(130).height(48).padRight(35);
        row1.add(btnSettings).width(130).height(48);

        Table row2 = new Table();
        row2.left();
        row2.add(dateLabel).padRight(15);
        row2.add(speedLabel).padRight(15);
        row2.add(btnPause).size(64,48).pad(0).padRight(2);
        row2.add(btnPlay).size(64,48).pad(0).padRight(2);
        row2.add(btnDoubleSpeed).size(64,48).pad(0).padRight(2);
        row2.add(btnQuadSpeed).size(64,48).pad(0).padRight(15);
        row2.add(btnMainMenu).width(200).height(48).pad(0).padRight(10);
        row2.add(btnExit).width(200).height(48).pad(0);

        Table logoColumn = new Table();
        logoColumn.add(logo).size(120, 80).bottom().left().padTop(50).padBottom(10).row();
        logoColumn.add().height(10);

        bottomHud.add(logoColumn).size(120, 120).padRight(20).bottom().left();
        bottomHud.add(row1).expandX().fillX().left().padTop(20).row();
        bottomHud.add().width(120).height(10);
        bottomHud.add(row2).expandX().fillX().left().padTop(10);

        // --- FELUGRÓ ABLAK (MODELL) FELÉPÍTÉSE ---
        modalOverlay = new Table();
        modalOverlay.setFillParent(true);
        modalOverlay.setBackground(skin.newDrawable("white", 0.08f, 0.08f, 0.08f, 0.62f));
        modalOverlay.setVisible(false);
        modalOverlay.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                boolean shouldResume = !wasPausedBeforeModal;
                hideActiveModal(shouldResume);
            }
        });

        modalRoot = new Table();
        modalRoot.setFillParent(true);
        modalRoot.setVisible(false);
        modalRoot.setTouchable(Touchable.childrenOnly);

        Table borderTable = new Table();
        borderTable.setBackground(skin.newDrawable("white", Color.BLACK));
        borderTable.pad(4);

        dialogTable = new Table();
        dialogTable.setBackground(skin.newDrawable("white", Color.valueOf("#b5b5b5")));
        dialogTable.pad(50);
        
        modalTitleLabel = new Label("", skin, "modal-title");
        modalContentLabel = new Label("FEJLESZTÉS ALATT!", skin, "modal-warning");

        // --- SZÜNET MENÜ INFORMÁCIÓK ---
        pauseInfoTable = new Table();
        pauseNameLabel = new Label("", skin, "modal-text");
        pauseMoneyLabel = new Label("", skin, "modal-text");
        pauseDateLabel = new Label("", skin, "modal-text");

        pauseInfoTable.add(new Label("Játékállás neve:", skin, "modal-text")).left().padRight(20).padBottom(15);
        pauseInfoTable.add(pauseNameLabel).left().padBottom(15).row();
        pauseInfoTable.add(new Label("Jelenlegi töke:", skin, "modal-text")).left().padRight(20).padBottom(15);
        pauseInfoTable.add(pauseMoneyLabel).left().padBottom(15).row();
        pauseInfoTable.add(new Label("Jelenlegi dátum:", skin, "modal-text")).left().padRight(20).padBottom(25);
        pauseInfoTable.add(pauseDateLabel).left().padBottom(25).row();
        
        // Gombok a Szünet menühöz
        pauseActionTable = new Table();
        TextButton btnPauseMainMenu = new TextButton("KILÉPÉS A FÖMENÜBE", skin);
        TextButton btnResumeGame = new TextButton("VISSZA A JÁTÉKBA", skin);
        pauseActionTable.add(btnPauseMainMenu).width(240).height(48).padRight(12);
        pauseActionTable.add(btnResumeGame).width(220).height(48);

        // Gomb a Fejlesztés alatt ablakhoz
        devActionTable = new Table();
        TextButton btnDevBack = new TextButton("VISSZA", skin);
        devActionTable.add(btnDevBack).width(200).height(48);

        // --- BEÁLLÍTÁSOK TARTALMA ---
        settingsTable = new Table();
        settingsTable.add(new Label("Zene hangereje:", skin, "modal-text")).left().padRight(20).padBottom(20);
        musicSlider = new Slider(0, 100, 1, false, skin);
        musicValueLabel = new Label("100%", skin, "modal-text");
        settingsTable.add(musicSlider).width(200).padBottom(20).padRight(15);
        settingsTable.add(musicValueLabel).width(50).padBottom(20).row();
        
        fullscreenCheckbox = new CheckBox(" Teljes kepernyos mod (Fullscreen)", skin);
        settingsTable.add(fullscreenCheckbox).colspan(3).left().padBottom(20).row();

        settingsTable.add(new Label("Max FPS:", skin, "modal-text")).left().padRight(20).padBottom(20);
        fpsSlider = new Slider(30, 60, 30, false, skin);
        fpsValueLabel = new Label("60", skin, "modal-text");
        settingsTable.add(fpsSlider).width(200).padBottom(20).padRight(15);
        settingsTable.add(fpsValueLabel).width(50).padBottom(20).row();

        // Gombok a Beállításokhoz
        settingsActionTable = new Table();
        TextButton btnSettingsDefault = new TextButton("ALAPÉRTELMEZETT", skin);
        TextButton btnSettingsSave = new TextButton("MENTÉS", skin);
        TextButton btnSettingsClose = new TextButton("BEZÁRÁS", skin);
        settingsActionTable.add(btnSettingsDefault).width(160).height(48).padRight(10);
        settingsActionTable.add(btnSettingsSave).width(160).height(48).padRight(10);
        settingsActionTable.add(btnSettingsClose).width(160).height(48);

        graphImage = new Image();
        graphLeftLabels = new Table();
        graphLeftLabels.defaults().left();
        graphBottomLabels = new Table();
        graphBottomLabels.defaults().left().padRight(0);

        graphTable = new Table();
        graphTable.setBackground(skin.newDrawable("dark_gray_pixel", Color.valueOf("#252525")));
        graphTable.pad(10);
        graphTable.add(graphLeftLabels).left().padRight(8).top();
        graphTable.add(graphImage).width(GRAPH_WIDTH).height(GRAPH_HEIGHT).top().row();
        graphTable.add().width(GRAPH_LEFT_MARGIN + 8).height(10);
        graphTable.add(graphBottomLabels).width(GRAPH_WIDTH).fillX().row();

        graphInfoLabel = new Label("Pénzstatisztika", skin, "modal-text");
        moneyHistory = new ArrayList<>();
        moneyDateHistory = new ArrayList<>();
        moneyHistory.add(player.getMoney());
        moneyDateHistory.add(gameDate);
        lastWeeklySnapshotDate = gameDate;
        updateGraphTexture();

        // --- MEGERŐSÍTŐ ABLAK (CONFIRM EXIT) TARTALMA ---
        confirmTable = new Table();
        confirmMessageLabel = new Label("", skin, "modal-text");
        
        TextButton btnConfirmSaveExit = new TextButton("MENTÉS ÉS KILÉPÉS", skin);
        TextButton btnConfirmExit = new TextButton("KILÉPÉS MENTÉS NÉLKÜL", skin);
        TextButton btnConfirmCancel = new TextButton("MÉGSE", skin);

        confirmTable.add(confirmMessageLabel).colspan(3).center().padBottom(30).row();
        confirmTable.add(btnConfirmSaveExit).width(240).height(48).padRight(10);
        confirmTable.add(btnConfirmExit).width(260).height(48).padRight(10);
        confirmTable.add(btnConfirmCancel).width(150).height(48).row();

        borderTable.add(dialogTable);
        modalRoot.add(borderTable).center();

        // GAME OVER

        gameOverOverlay = new Table();
        gameOverOverlay.setFillParent(true);
        gameOverOverlay.setBackground(skin.newDrawable("white", 0f, 0f, 0f, 0.85f));
        gameOverOverlay.setVisible(false);

        Table gameOverDialog = new Table();
        gameOverDialog.setBackground(skin.newDrawable("white", Color.valueOf("#808080")));
        gameOverDialog.pad(60);

        gameOverLabel = new Label("GAME OVER", skin, "game-over-title");

        Label subLabel = new Label("Csödbe vitted az országot!", skin, "modal-text");
        subLabel.setColor(Color.LIGHT_GRAY);

        TextButton btnGameOverSaveExit = new TextButton("MENTÉS ÉS KILÉPÉS", skin);
        TextButton btnGameOverExit = new TextButton("KILÉPÉS MENTÉS NÉLKÜL", skin);

        Table gameOverButtons = new Table();
        gameOverButtons.add(btnGameOverSaveExit).width(260).height(55).padRight(15);
        gameOverButtons.add(btnGameOverExit).width(260).height(55);

        gameOverDialog.add(gameOverLabel).center().padBottom(20).row();
        gameOverDialog.add(subLabel).center().padBottom(40).row();
        gameOverDialog.add(gameOverButtons).center();

        gameOverOverlay.add(gameOverDialog).center();

        dialogTable.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) { event.stop(); }
        });

        // --- ESEMÉNYKEZELŐK ---
        btnUndo.addListener(new ClickListener() { @Override public void clicked(InputEvent e, float x, float y) { if (onUndoRequested != null) onUndoRequested.run(); }});
        btnRedo.addListener(new ClickListener() { @Override public void clicked(InputEvent e, float x, float y) { if (onRedoRequested != null) onRedoRequested.run(); }});
        btnPencil.addListener(new ClickListener() { @Override public void clicked(InputEvent e, float x, float y) { if (onPencilClick != null) onPencilClick.run(); }});
        btnNotepad.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                showNotesModal();
            }
        });
        btnGraph.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                showDevelopmentModal("GRAFIKON");
            }
        });
        
        btnPause.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                if (onPauseRequested != null) {
                    setPaused(true);
                    activeModel = ActiveModel.PAUSE_CLICKED;
                    onPauseRequested.run();
                }
            }
        });

        btnPlay.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                setGameSpeed(1.0f); setPaused(false);
                activeModel = ActiveModel.NONE;
                if (onResumeRequested != null) onResumeRequested.run();
            }
        });

        btnDoubleSpeed.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                setGameSpeed(2.0f);
                activeModel = ActiveModel.NONE;
                if (paused) { setPaused(false); if (onResumeRequested != null) onResumeRequested.run(); }
            }
        });

        btnQuadSpeed.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                setGameSpeed(4.0f);
                activeModel = ActiveModel.NONE;
                if (paused) { setPaused(false); if (onResumeRequested != null) onResumeRequested.run(); }
            }
        });

        btnSave.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                onSaveRequested.run(); 
                final Label saveLabel = new Label("Jatek mentve!", getSkin());
                saveLabel.setPosition(Gdx.graphics.getWidth() / 2f - saveLabel.getWidth() / 2f, 100);
                getStage().addActor(saveLabel);
                saveLabel.addAction(Actions.sequence(Actions.alpha(0), Actions.fadeIn(0.5f), Actions.delay(1.5f), Actions.fadeOut(0.5f), Actions.removeActor()));
            }
        });

        // --- A HUD BEÁLLÍTÁSOK GOMBJA ---
        btnSettings.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                showModal("BEÁLLÍTÁSOK", ActiveModel.SETTINGS);
            }
        });

        btnMainMenu.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                showExitConfirmation("Biztosan kilépsz a fömenübe?", () -> {
                    hideActiveModal(false);
                    if (onMainMenuClick != null) onMainMenuClick.run();
                });
            }
        });
        
        btnExit.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                showExitConfirmation("Biztosan teljesen kilépsz a játékból?", () -> {
                    Gdx.app.exit();
                });
            }
        });

        // --- MODAL GOMB ESEMÉNYEK ---
        btnPauseMainMenu.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                showExitConfirmation("Biztosan kilépsz a fömenübe?", () -> {
                    hideActiveModal(false);
                    if (onMainMenuClick != null) onMainMenuClick.run();
                });
            }
        });

        btnResumeGame.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) { hideActiveModal(true); }
        });
        
        btnDevBack.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) { hideActiveModal(true); }
        });

        // --- MEGERŐSÍTŐ ABLAK GOMBJAI ---
        btnConfirmSaveExit.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                if (onSaveRequested != null) onSaveRequested.run();
                if (pendingExitAction != null) pendingExitAction.run();
            }
        });

        btnConfirmExit.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                if (pendingExitAction != null) pendingExitAction.run();
            }
        });

        btnConfirmCancel.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                // Visszaállítjuk azt az ablakot, amiből megnyitották a kilépést
                if (previousModel == ActiveModel.PAUSE) {
                    showPauseMenuModal();
                } else if (previousModel == ActiveModel.SETTINGS) {
                    showModal("BEÁLLÍTÁSOK", ActiveModel.SETTINGS);
                } else {
                    hideActiveModal(true); // Ha csak simán játék közben nyomták meg
                }
            }
        });

        // --- BEÁLLÍTÁSOK ESEMÉNYEK ---
        musicSlider.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                musicValueLabel.setText((int)musicSlider.getValue() + "%");
                // A Main osztály dinamikus elérése képernyőváltás nélkül
                if (Gdx.app.getApplicationListener() instanceof Main) {
                    ((Main)Gdx.app.getApplicationListener()).setMusicVolume(musicSlider.getValue() / 100f);
                }
            }
        });

        fpsSlider.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                fpsValueLabel.setText((int)fpsSlider.getValue() + "");
            }
        });

        btnSettingsDefault.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                musicSlider.setValue(100);
                fullscreenCheckbox.setChecked(false);
                fpsSlider.setValue(60);
            }
        });

        btnSettingsSave.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                saveSettings();
                applySettings(); 
            }
        });

        btnSettingsClose.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) { hideActiveModal(true); }
        });

        // GAME OVER események

        btnGameOverSaveExit.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                if (onSaveRequested != null) onSaveRequested.run();
                if (onMainMenuClick != null) onMainMenuClick.run();
            }
        });

        btnGameOverExit.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                if (onMainMenuClick != null) onMainMenuClick.run();
            }
        });

        stage.addActor(bottomHud);
        stage.addActor(modalOverlay);
        stage.addActor(modalRoot);
        stage.addActor(gameOverOverlay);
    }


    // --- BEÁLLÍTÁS METÓDUSOK ---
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
    }

    private void applySettings() {
        if (fullscreenCheckbox.isChecked()) {
            DisplayMode currentMode = Gdx.graphics.getDisplayMode();
            Gdx.graphics.setFullscreenMode(currentMode);
        } else {
            Gdx.graphics.setWindowedMode(1280, 720); 
        }
        Gdx.graphics.setForegroundFPS((int)fpsSlider.getValue());
    }

    public Skin getSkin() { return skin; }
    public Stage getStage() { return stage; }
    public void setPlacementActive(boolean active) { this.placementActive = active; }

    public void act(float delta) {
        fpsLabel.setText("FPS: " + Gdx.graphics.getFramesPerSecond());
        moneyLabel.setText("Töke: " + player.getMoney() + " HUF");

        if (!modalVisible && !paused) {
            timeAccumulator += delta * gameSpeedMultiplier;
            while (timeAccumulator >= DAY_INTERVAL) {
                gameDate = gameDate.plusDays(1);
                timeAccumulator -= DAY_INTERVAL;
                while (!gameDate.isBefore(lastWeeklySnapshotDate.plusDays(7))) {
                    moneyHistory.add(player.getMoney());
                    moneyDateHistory.add(gameDate);
                    lastWeeklySnapshotDate = lastWeeklySnapshotDate.plusDays(7);
                    updateGraphTexture();
                }
            }
        }

        dateLabel.setText("Dátum: " + gameDate.format(DATE_FORMATTER));
        updateSpeedLabel();

        // ESC csak akkor, ha más rendszer még nem fogyasztotta el
        if (!escConsumed && Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            if (modalVisible) {
                boolean shouldResume = !wasPausedBeforeModal;
                hideActiveModal(shouldResume);
            } else if (!placementActive) {
                showPauseMenuModal();
            }
        }

        // Frame végén reseteljük
        escConsumed = false;

        stage.act(delta);
    }

    public void draw() { stage.draw(); }
    public void dispose() { stage.dispose(); skin.dispose(); }

    private void showDevelopmentModal(String title) { showModal(title, ActiveModel.DEVELOPMENT); }
    private void showNotesModal() { showModal("JÁRMUVEK", ActiveModel.NOTES); }
    private void showPauseMenuModal() { showModal("SZÜNET", ActiveModel.PAUSE); }

    // --- Metódus a megerősítő ablak hívásához bárhonnan ---
    private void showExitConfirmation(String message, Runnable exitAction) {
        this.pendingExitAction = exitAction;
        this.previousModel = this.activeModel; // Eltároljuk, honnan kattintottak rá
        
        confirmMessageLabel.setText(message);
        showModal("KILÉPÉS", ActiveModel.CONFIRM_EXIT);
    }

    // --- DINAMIKUS ABLAK FELÉPÍTÉS ---
    private void showModal(String title, ActiveModel type) {
        if (modalVisible && activeModel == type) return; 
        
        if (!modalVisible) {
            wasPausedBeforeModal = paused;
        }
        activeModel = type;
        modalTitleLabel.setText(title);
        
        // Letakarítjuk a táblát és az aktuális állapotnak megfelelően építjük újra
        dialogTable.clearChildren();
        dialogTable.add(modalTitleLabel).center().padBottom(30).row();
        
        if (type == ActiveModel.PAUSE) {
            // Adatok frissítése minden megnyitáskor
            pauseNameLabel.setText(player.name != null ? player.name : "Ismeretlen");
            pauseMoneyLabel.setText(player.getMoney() + " HUF");
            pauseDateLabel.setText(gameDate.format(DATE_FORMATTER));
            dialogTable.add(pauseInfoTable).center().padBottom(20).row();
            dialogTable.add(pauseActionTable).center();
        } else if (type == ActiveModel.DEVELOPMENT) {
            updateGraphTexture();
            dialogTable.add(graphInfoLabel).center().padBottom(20).row();
            dialogTable.add(graphTable).center().padBottom(20).row();
            dialogTable.add(devActionTable).center();
        } else if (type == ActiveModel.NOTES) {
            modalContentLabel.setText("Jármuvek");
            dialogTable.add(modalContentLabel).center().padBottom(20).row();

            Table notesContent = new Table();
            notesContent.defaults().left().padBottom(10);

            ArrayList<Vehicle> vehicles = player.getMyVehicles();
            if (vehicles.isEmpty()) {
                notesContent.add(new Label("Jelenleg nincs járműved.", skin)).center().row();
            } else {
                notesContent.add(new Label("Flottád összesen: " + vehicles.size() + " jármu", skin)).colspan(2).left().padBottom(15).row();
                for (Vehicle v : vehicles) {
                    String status = "Szabad";
                    
                    // Bus speciális kezelése (RouteOffer)
                    if (v instanceof io.github.some_example_name.VehicleType.Bus) {
                        io.github.some_example_name.VehicleType.Bus bus = (io.github.some_example_name.VehicleType.Bus) v;
                        if (bus.hasRouteAssignment()) {
                            io.github.some_example_name.Offer.RouteOffer route = bus.getAssignedRoute();
                            status = "Foglalt: " + route.getName();
                        }
                    }
                    // Teherautó és más járművek (Offer)
                    else if (v.hasAssignment() && v.getAssignedOffer() != null) {
                        String destination = v.getAssignedOffer().getTo() != null
                            ? v.getAssignedOffer().getTo().getTypeName()
                            : "Ismeretlen";
                        status = "Foglalt: " + destination + "ba/be";
                    }
                    
                    String line = v.getName() + " (" + v.getCategory().name() + ") - "
                        + (int)v.getFulfillment() + "% - " + status;
                    notesContent.add(new Label(line, skin)).left().expandX().colspan(2).row();
                }
            }

            ScrollPane scrollPane = new ScrollPane(notesContent, skin);
            scrollPane.setFadeScrollBars(false);
            scrollPane.setScrollbarsOnTop(true);
            dialogTable.add(scrollPane).width(560).height(280).center().padBottom(20).row();
            dialogTable.add(devActionTable).center();
        } else if (type == ActiveModel.SETTINGS) {
            loadSettings(); // Mindig a friss értéket húzzuk be
            dialogTable.add(settingsTable).center().padBottom(30).row();
            dialogTable.add(settingsActionTable).center();
        } else if (type == ActiveModel.CONFIRM_EXIT) {
            dialogTable.add(confirmTable).center();
        }

        modalVisible = true;
        modalOverlay.setVisible(true);
        modalRoot.setVisible(true);

        bottomHud.setTouchable(Touchable.disabled);
        
        // Minden felugró ablaknál szüneteltetjük a játékot
        setPaused(true);
        if (onPauseRequested != null) onPauseRequested.run();
    }

    private void hideActiveModal(boolean resumeGame) {
        if (!modalVisible) return;
        modalVisible = false;
        modalOverlay.setVisible(false);
        modalRoot.setVisible(false);
        bottomHud.setTouchable(Touchable.enabled);
        if (resumeGame) {
            setPaused(false);
            activeModel = ActiveModel.NONE;
            if (onResumeRequested != null) onResumeRequested.run();
        } else {
            activeModel = paused ? ActiveModel.PAUSE_CLICKED : ActiveModel.NONE;
        }
    }

    private void updateGraphTexture() {
        int width = 560;
        int height = 320;
        int leftMargin = 60;
        int rightMargin = 20;
        int bottomMargin = 50;
        int topMargin = 20;
        int graphWidth = width - leftMargin - rightMargin;
        int graphHeight = height - bottomMargin - topMargin;

        if (graphTexture != null) {
            graphTexture.dispose();
        }

        Pixmap pixmap = new Pixmap(width, height, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.valueOf("#202020"));
        pixmap.fill();

        int graphTop = topMargin;
        int graphBottom = height - bottomMargin;

        // axis lines
        pixmap.setColor(Color.WHITE);
        pixmap.fillRectangle(leftMargin, graphBottom, graphWidth, 2);
        pixmap.fillRectangle(leftMargin, graphTop, 2, graphHeight);

        // grid lines
        pixmap.setColor(Color.valueOf("#404040"));
        for (int i = 1; i <= 4; i++) {
            int y = graphTop + (graphHeight * i / 5);
            pixmap.drawLine(leftMargin, y, leftMargin + graphWidth, y);
        }

        int min = 0;
        int max = 1;
        if (!moneyHistory.isEmpty()) {
            min = moneyHistory.stream().mapToInt(Integer::intValue).min().orElse(0);
            max = moneyHistory.stream().mapToInt(Integer::intValue).max().orElse(min + 1);
            if (min == max) {
                max = min + 1;
            }
        }

        if (!moneyHistory.isEmpty()) {
            int points = moneyHistory.size();
            float stepX = points > 1 ? (float) graphWidth / points : graphWidth;
            
            int labelInterval = 1;
            while (moneyHistory.size() / (double) labelInterval > 10) {
                labelInterval *= 2;
            }

            int pointRadius = Math.max(2, Math.min(GRAPH_POINT_RADIUS, Math.round(stepX * 0.35f)));
            pixmap.setColor(Color.WHITE);
            
            for (int i = 0; i < points; i++) {
                if (i % labelInterval == 0 || i == points - 1) {
                    int x = leftMargin + Math.round(stepX * i + stepX / 2f);
                    pixmap.drawLine(x, graphBottom, x, graphBottom - 8);
                }
            }

            pixmap.setColor(Color.valueOf("#00ffb0"));
            int prevX = -1, prevY = -1;
            
            for (int i = 0; i < points; i++) {
                if (i % labelInterval == 0 || i == points - 1) {
                    int x = leftMargin + Math.round(stepX * i + stepX / 2f);
                    int y = graphBottom - Math.round((moneyHistory.get(i) - min) * (float) graphHeight / (max - min));
                    
                    if (prevX != -1) {
                        pixmap.drawLine(prevX, prevY, x, y);
                    }
                    pixmap.fillCircle(x, y, pointRadius);
                    prevX = x;
                    prevY = y;
                }
            }
        }

        graphTexture = new Texture(pixmap);
        pixmap.dispose();
        graphImage.setDrawable(new TextureRegionDrawable(new TextureRegion(graphTexture)));

        graphLeftLabels.clear();
        int tickCount = 5;
        float labelHeight = graphHeight / (float) (tickCount - 1);
        for (int i = 0; i < tickCount; i++) {
            int value = max - Math.round((max - min) * i / (float) (tickCount - 1));
            graphLeftLabels.add(new Label(value + " HUF", skin)).left().width(GRAPH_LEFT_MARGIN - 8).height(labelHeight).row();
        }

        graphBottomLabels.clear();
        if (!moneyDateHistory.isEmpty()) {
            int points = moneyDateHistory.size();
            float stepX = points > 1 ? (float) GRAPH_WIDTH / points : GRAPH_WIDTH;
            int labelInterval = 1;
            while (moneyDateHistory.size() / (double) labelInterval > 10) {
                labelInterval *= 2;
            }

            for (int i = 0; i < moneyDateHistory.size(); i++) {
                LocalDate date = moneyDateHistory.get(i);
                if (i % labelInterval == 0 || i == moneyDateHistory.size() - 1) {
                    graphBottomLabels.add(new Label(String.format("%02d.%02d", date.getMonthValue(), date.getDayOfMonth()), skin)).width(stepX).center();
                } else {
                    graphBottomLabels.add(new Label("", skin)).width(stepX).center();
                }
            }
        }
    }

    private String getCurrentDateString() { return LocalDate.now().format(DATE_FORMATTER); }

    private TextureRegionDrawable loadIcon(String filename) {
        try {
            Texture texture = new Texture(Gdx.files.internal(filename));
            return new TextureRegionDrawable(new TextureRegion(texture));
        } catch (Exception e) {
            System.out.println("Icon not found: " + filename);
            return null;
        }
    }

    private ImageButton createImageButton(TextureRegionDrawable drawable, String fallbackText) {
        if (drawable != null) {
            ImageButton.ImageButtonStyle style = new ImageButton.ImageButtonStyle();
            style.imageUp = drawable; style.imageDown = drawable; style.imageOver = drawable;
            return new ImageButton(style);
        } else {
            return new ImageButton(skin, "default");
        }
    }

    public void showGameOver() {
        gameOverOverlay.setVisible(true);
        bottomHud.setTouchable(Touchable.disabled);
        modalOverlay.setVisible(false);
        modalRoot.setVisible(false);
    }

    public void setGameSpeed(float multiplier) {
        if (multiplier > 0) {
            gameSpeedMultiplier = multiplier;
            updateSpeedLabel();
        }
    }

    private void setPaused(boolean paused) {
        this.paused = paused;
        updateSpeedLabel();
    }

    private void updateSpeedLabel() {
        if (paused || (modalVisible && activeModel == ActiveModel.PAUSE)) {
            speedLabel.setText("Sebesség: 0x");
        } else {
            speedLabel.setText("Sebesség: " + (int) gameSpeedMultiplier + "x");
        }
    }

    public void setEscConsumed(boolean consumed) {
        this.escConsumed = consumed;
    }

    public float getGameSpeed() { return gameSpeedMultiplier; }
    public int getGameYear() { return gameDate.getYear(); }
    public int getGameMonth() { return gameDate.getMonthValue(); }
    public int getGameDay() { return gameDate.getDayOfMonth(); }
    public ActiveModel getActiveModel() { return activeModel; }
    public void setGameDate(int year, int month, int day) { this.gameDate = java.time.LocalDate.of(year, month, day); }
}