package io.github.some_example_name;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.ImageButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.JsonWriter;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Hud {
    // A HUD dátumát egységes, év.hónap.nap formátumban jelenítjük meg.
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy.MM.dd");

    // Ezzel különítjük el, hogy fejlesztés modell vagy szünet menü van nyitva.
    private enum ActiveModel {
        NONE,
        DEVELOPMENT,
        PAUSE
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
    private final Table modalActionTable;
    private final Table modalOverlay;
    private final Table modalRoot;
    private final Label fpsLabel;
    private boolean modalVisible;
    private ActiveModel activeModel;
    private boolean paused;
    private boolean wasPausedBeforeModal = false;

    private final Runnable onPencilClick;
    private boolean placementActive = false;


    private static final float DAY_INTERVAL = 10.0f; // 10 másodperc egy nap
    private LocalDate gameDate;
    private float timeAccumulator = 0;
    private float gameSpeedMultiplier = 1.0f; // 1x = normál sebesség, 2x = dupla sebesség, 4x = négyszeres sebesség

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
        skin = new Skin();

        BitmapFont defaultFont = new BitmapFont();
        defaultFont.getData().setScale(1.0f); // kisebb szövegméret a HUD-on
        skin.add("default", defaultFont);

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        skin.add("white", new Texture(pixmap));
        pixmap.dispose();

        Label.LabelStyle labelStyle = new Label.LabelStyle();
        labelStyle.font = skin.getFont("default");
        labelStyle.fontColor = Color.WHITE;
        skin.add("default", labelStyle);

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

        // --- FPS Számláló (Fehér, megnövelt méret) ---
        Label.LabelStyle fpsStyle = new Label.LabelStyle();
        fpsStyle.font = skin.getFont("default");
        fpsStyle.fontColor = Color.WHITE;

        fpsLabel = new Label("FPS: 60", fpsStyle);
        fpsLabel.setFontScale(1.5f); // Kicsivel nagyobb méret

        // Készítünk egy felső táblázatot, ami a bal felső sarokba tapad
        Table topHud = new Table();
        topHud.setFillParent(true);
        topHud.top().left();
        topHud.add(fpsLabel).pad(15);

        stage.addActor(topHud);

        // Alsó HUD tábla
        Table bottomHud = new Table();
        bottomHud.setPosition(0, 0);
        bottomHud.setWidth(width);
        bottomHud.setHeight(175); // fix alsó sáv magasság, hogy elférjen a lejjebb tolt logó
        bottomHud.bottom().left();
        bottomHud.pad(8);
        bottomHud.setBackground(skin.newDrawable("white", 0.4f, 0.4f, 0.4f, 1.0f));

        // Logo (PNG) + tőke/dátum
        Image logo = null;
        logo = new Image(new Texture(Gdx.files.internal("Urban_Flow_logo_edited.png")));

        moneyLabel = new Label("Töke: " + player.getMoney() + " HUF", skin);
        dateLabel = new Label("Dátum: " + getCurrentDateString(), skin);
        speedLabel = new Label("Sebesség: 1x", skin);

        // Ikon gombok létrehozása
        ImageButton btnUndo = createImageButton(loadIcon("undo.png"), "↶");
        ImageButton btnRedo = createImageButton(loadIcon("redo.png"), "↷");
        ImageButton btnGarbage = createImageButton(loadIcon("garbage.png"), "🗑");
        ImageButton btnPencil = createImageButton(loadIcon("pencil.png"), "✏");
        ImageButton btnNotepad = createImageButton(loadIcon("notepad.png"), "📝");
        ImageButton btnGraph = createImageButton(loadIcon("graph.png"), "📈");

        // Idővezérlő gombok
        ImageButton btnPause = createImageButton(loadIcon("pause.png"), "||");
        ImageButton btnPlay = createImageButton(loadIcon("start.png"), ">");
        ImageButton btnDoubleSpeed = createImageButton(loadIcon("double_spped.png"), ">>");
        ImageButton btnQuadSpeed = createImageButton(loadIcon("quadruple_speed.png"), ">>>"); 

        TextButton btnSave = new TextButton("MENTÉS", skin);
        TextButton btnSettings = new TextButton("BEÁLLÍTÁS", skin);
        TextButton btnMainMenu = new TextButton("KILÉPÉS A FÖMENÜBE", skin);
        TextButton btnExit = new TextButton("KILÉPÉS A JÁTÉKBÓL", skin);

        // Két sor információ+ikonok+gombok elrendezése
        Table row1 = new Table(); // Tőke + 6 ikon + Mentés/Beállítás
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

        Table row2 = new Table(); // Dátum + sebesség + 4 ikon + kilépések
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

        logoColumn.add(logo).size(120, 80).bottom().left().padTop(50).padBottom(10);
        
        logoColumn.row();
        logoColumn.add().height(10);

        bottomHud.add(logoColumn).size(120, 120).padRight(20).bottom().left();
        bottomHud.add(row1).expandX().fillX().left().padTop(20);

        bottomHud.row();
        bottomHud.add().width(120).height(10);
        bottomHud.add(row2).expandX().fillX().left().padTop(10);

        // Kattintáskezelők ikonokhoz
        btnUndo.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                System.out.println("UNDO clicked");
                if (onUndoRequested != null) {
                    onUndoRequested.run();
                }
            }
        });
        btnRedo.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                System.out.println("REDO clicked");
                if (onRedoRequested != null) {
                    onRedoRequested.run();
                }
            }
        });
        btnGarbage.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                System.out.println("GARBAGE clicked");
            }
        });
        btnPencil.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                if (onPencilClick != null){
                    System.out.println("PENCIL CLICKED");
                    onPencilClick.run();
                }
                    
            }
        });
        btnNotepad.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                System.out.println("NOTEPAD clicked");
            }
        });
        btnGraph.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                System.out.println("GRAPH clicked");
            }
        });
        btnPause.addListener(new ClickListener() {
            @Override 
            public void clicked(InputEvent event, float x, float y) {
                if (onPauseRequested != null) {
                    System.out.println("PAUSE clicked");
                    setPaused(true);
                    onPauseRequested.run(); // Ez hívja meg a Game2 pauseGame() metódusát
                }
            }
        });

        btnPlay.addListener(new ClickListener() {
            @Override 
            public void clicked(InputEvent event, float x, float y) {
                setGameSpeed(1.0f);
                setPaused(false);
                if (onResumeRequested != null) {
                    System.out.println("PLAY clicked");
                    onResumeRequested.run(); // Ez hívja meg a Game2 resumeGame() metódusát
                }
            }
        });

        btnDoubleSpeed.addListener(new ClickListener() {
            @Override 
            public void clicked(InputEvent event, float x, float y) {
                setGameSpeed(2.0f);
                if (paused) {
                    setPaused(false);
                    if (onResumeRequested != null) {
                        onResumeRequested.run();
                    }
                }
                System.out.println("Double speed (2x) activated");
            }
        });

        btnQuadSpeed.addListener(new ClickListener() {
            @Override 
            public void clicked(InputEvent event, float x, float y) {
                setGameSpeed(4.0f);
                if (paused) {
                    setPaused(false);
                    if (onResumeRequested != null) {
                        onResumeRequested.run();
                    }
                }
                System.out.println("Quadruple speed (4x) activated");
            }
        });

        // Hud.java (a gomb listenerje)
        btnSave.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                // 1. Meghívjuk a Game2-től kapott mentési funkciót
                System.out.println("SAVE clicked");
                onSaveRequested.run(); 

                // 2. Csak a vizuális visszajelzés marad itt
                final Label saveLabel = new Label("Jatek mentve!", getSkin());
                saveLabel.setPosition(Gdx.graphics.getWidth() / 2f - saveLabel.getWidth() / 2f, 100);
                getStage().addActor(saveLabel);

                saveLabel.addAction(Actions.sequence(
                    Actions.alpha(0),
                    Actions.fadeIn(0.5f),
                    Actions.delay(1.5f),
                    Actions.fadeOut(0.5f),
                    Actions.removeActor()
                ));
            }
        });
        btnSettings.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                showDevelopmentModal("BEÁLLÍTÁS");
            }
        });
        btnMainMenu.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                if (onMainMenuClick != null) {
                    onMainMenuClick.run();
                }
            }
        });
        btnExit.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                Gdx.app.exit();
            }
        });

        // Fél-átlátszó réteg a háttér sötétítésére, ez adja az elmosódott hatást is.
        modalOverlay = new Table();
        modalOverlay.setFillParent(true);
        modalOverlay.setBackground(skin.newDrawable("white", 0.08f, 0.08f, 0.08f, 0.62f));
        modalOverlay.setVisible(false);
        modalOverlay.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                boolean shouldResume = activeModel == ActiveModel.PAUSE && !wasPausedBeforeModal;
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

        Table dialogTable = new Table();
        dialogTable.setBackground(skin.newDrawable("white", Color.valueOf("#b5b5b5")));
        dialogTable.pad(50);
        modalTitleLabel = new Label("", skin, "modal-title");
        modalContentLabel = new Label("FEJLESZTÉS ALATT!", skin, "modal-warning");
        TextButton btnPauseMainMenu = new TextButton("KILÉPÉS A FÖMENÜBE", skin);
        TextButton btnResumeGame = new TextButton("VISSZA A JÁTÉKBA", skin);
        modalActionTable = new Table();
        modalActionTable.add(btnPauseMainMenu).width(240).height(48).padRight(12);
        modalActionTable.add(btnResumeGame).width(220).height(48);
        dialogTable.add(modalTitleLabel).center().padBottom(30).row();
        dialogTable.add(modalContentLabel).center().padBottom(30).row();
        dialogTable.add(modalActionTable).center();

        borderTable.add(dialogTable);
        modalRoot.add(borderTable).center();

        // A felugró ablakra kattintás ne zárja be a modalt, csak a háttérkattintás.
        dialogTable.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                event.stop();
            }
        });

        btnPauseMainMenu.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                // A szünet menüből közvetlenül visszalépünk a főmenüre.
                hideActiveModal(false);
                if (onMainMenuClick != null) {
                    onMainMenuClick.run();
                }
            }
        });

        btnResumeGame.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                // A játék folytatása: modell bezárása és RUNNING állapot visszaállítása.
                hideActiveModal(true);
            }
        });

        stage.addActor(bottomHud);
        stage.addActor(modalOverlay);
        stage.addActor(modalRoot);
    }

    public Skin getSkin() {
        return skin;
    }

    public Stage getStage() {
        return stage;
    }

    public void setPlacementActive(boolean active) {
        this.placementActive = active;
    }

    public void act(float delta) {
        fpsLabel.setText("FPS: " + Gdx.graphics.getFramesPerSecond());
        moneyLabel.setText("Töke: " + player.getMoney() + " HUF");

        // Időmúlás kezelése: Csak akkor telik az idő, ha nincs modal (szünet/fejlesztés) nyitva
        if (!modalVisible) {
            timeAccumulator += delta * gameSpeedMultiplier; // A sebesség szorzóval számolunk
            if (timeAccumulator >= DAY_INTERVAL) {
                gameDate = gameDate.plusDays(1); // Ugrik egy napot
                timeAccumulator -= DAY_INTERVAL; // Visszaállítjuk a számlálót
            }
        }

        // A frissített játékbeli dátumot és sebességet írjuk ki
        dateLabel.setText("Dátum: " + gameDate.format(DATE_FORMATTER));
        updateSpeedLabel();

        // ESC billentyű figyelése
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            if (modalVisible) {
                boolean shouldResume = activeModel == ActiveModel.PAUSE && !wasPausedBeforeModal;
                hideActiveModal(shouldResume);
            } else if (!placementActive) {
                showPauseMenuModal();
            }
        }

        stage.act(delta);
    }

    public void draw() {
        stage.draw();
    }

    public void dispose() {
        stage.dispose();
        skin.dispose();
    }

    private void showDevelopmentModal(String title) {
        showModal(title, ActiveModel.DEVELOPMENT);
    }

    private void showPauseMenuModal() {
        showModal("SZÜNET", ActiveModel.PAUSE);
    }

    private void showModal(String title, ActiveModel type) {
        if (modalVisible) {
            return;
        }
        wasPausedBeforeModal = paused;
        // Megnyitáskor beállítjuk az adott ablak típusát és szüneteltetjük a játékmenetet.
        activeModel = type;
        modalTitleLabel.setText(title);
        modalActionTable.setVisible(type == ActiveModel.PAUSE);
        modalVisible = true;
        modalOverlay.setVisible(true);
        modalRoot.setVisible(true);
        if (type == ActiveModel.PAUSE) {
            setPaused(true);
        }
        if (onPauseRequested != null) {
            onPauseRequested.run();
        }
    }

    private void hideActiveModal(boolean resumeGame) {
        if (!modalVisible) {
            return;
        }
        // Bezáráskor eltüntetjük a rétegeket és visszaállítjuk a futó játékállapotot.
        activeModel = ActiveModel.NONE;
        modalVisible = false;
        modalOverlay.setVisible(false);
        modalRoot.setVisible(false);
        if (resumeGame) {
            setPaused(false);
            if (onResumeRequested != null) {
                onResumeRequested.run();
            }
        }
    }

    // Helper: ikont betölt vagy null-t ad vissza
    private String getCurrentDateString() {
        return LocalDate.now().format(DATE_FORMATTER);
    }

    // Helper: ikont betölt vagy null-t ad vissza
    private TextureRegionDrawable loadIcon(String filename) {
        try {
            // Az assets/ mappa automatikusan elérhető
            Texture texture = new Texture(Gdx.files.internal(filename));
            return new TextureRegionDrawable(new TextureRegion(texture));
        } catch (Exception e) {
            System.out.println("Icon not found: " + filename);
            return null;
        }
    }

    // Helper: ImageButton létrehozása fallback szöveggel
    private ImageButton createImageButton(TextureRegionDrawable drawable, String fallbackText) {
        if (drawable != null) {
            ImageButton.ImageButtonStyle style = new ImageButton.ImageButtonStyle();
            style.imageUp = drawable;
            style.imageDown = drawable;
            style.imageOver = drawable;
            return new ImageButton(style);
        } else {
            // Fallback: szöveges gomb
            return new ImageButton(skin, "default");
        }
    }

    // Játék sebességének beállítása (1.0f = normál, 2.0f = 2x, 4.0f = 4x, stb.)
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

    // Segéd: frissíti a sebességcímkét, és szünet esetén 0x-t mutat
    private void updateSpeedLabel() {
        if (paused || (modalVisible && activeModel == ActiveModel.PAUSE)) {
            speedLabel.setText("Sebesség: 0x");
        } else {
            speedLabel.setText("Sebesség: " + (int) gameSpeedMultiplier + "x");
        }
    }

    // Játék jelenlegi sebességének lekérdezése
    public float getGameSpeed() {
        return gameSpeedMultiplier;
    }

    public int getGameYear() {
    return gameDate.getYear();
    }

    public int getGameMonth() {
        return gameDate.getMonthValue();
    }

    public int getGameDay() {
        return gameDate.getDayOfMonth();
    }

    public void setGameDate(int year, int month, int day) {
        this.gameDate = java.time.LocalDate.of(year, month, day);
    }
}