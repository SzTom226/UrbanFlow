package io.github.some_example_name;

import java.text.SimpleDateFormat;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.files.FileHandle;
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
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import java.text.SimpleDateFormat;
import java.util.Date;

public class LoadGameScreen extends ScreenAdapter {
    private final Main game;
    private Stage stage;
    private Texture background;
    private Skin skin;
    private Table slotsTable;
    private String selectedFileName = null; // Aktuálisan kijelölt fájl
    private Table selectedSlotUI = null;

    public LoadGameScreen(Main game) {
        this.game = game;
        stage = new Stage(new StretchViewport(1280, 720));
        Gdx.input.setInputProcessor(stage);

        background = new Texture("main_menu_background.png");
        Image backgroundImage = new Image(background);
        backgroundImage.setFillParent(true);
        stage.addActor(backgroundImage);

        createSkin();

        // FŐ KERET (Szürke háttér)
        Table mainContainer = new Table();
        mainContainer.setFillParent(true);
        
        Table windowTable = new Table();
        windowTable.setBackground(skin.newDrawable("white_pixel", Color.valueOf("#aaaaaa")));
        windowTable.add().expand().fill(); // Ez tartja meg a méretet

        // 1. FEJLÉC (Fehér sáv)
        Table headerTable = new Table();
        headerTable.setBackground(skin.newDrawable("white_pixel", Color.WHITE));
        Label titleLabel = new Label("BETÖLTÉS", skin, "title");
        headerTable.add(titleLabel).expandX().center().padLeft(100);
        
        // Vissza gomb a fejléc jobb szélén
        TextButton btnSmallBack = new TextButton("<-", skin);
        headerTable.add(btnSmallBack).size(50).padRight(10);
        
        // 2. MENTÉSI HELYEK (Dinamikusan töltve)
        slotsTable = new Table();
        slotsTable.pad(20);
        refreshSaveSlots(); // Itt töltjük be a fájlokat

        // 3. ALSÓ GOMBOK
        Table footerTable = new Table();
        TextButton btnLoad = new TextButton("JÁTÉKÁLLÁS BETÖLTÉSE", skin);
        TextButton btnDelete = new TextButton("MENTÉS TÖRLÉSE", skin); // ÚJ GOMB
        TextButton btnBack = new TextButton("KILÉPÉS A MENÜBE", skin);
        
        footerTable.add(btnLoad).width(350).height(60).padRight(20);
        footerTable.add(btnDelete).width(350).height(60).padRight(20); // Törlés hozzáadva
        footerTable.add(btnBack).width(350).height(60);

        // ÖSSZEÁLLÍTÁS
        Table root = new Table();
        root.setFillParent(true);
        root.add(headerTable).fillX().height(80).row();
        root.add(new ScrollPane(slotsTable)).expand().fill().row(); // Gördíthető, ha sok van
        root.add(footerTable).height(120).fillX().row();
        
        stage.addActor(root);

        // ESEMÉNYKEZELŐK
        btnLoad.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (selectedFileName != null) {
                    loadSelectedGame(selectedFileName);
                }
            }
        });

        // Törlés gomb logikája
        btnDelete.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (selectedFileName != null) {
                    Gdx.files.local("saves/" + selectedFileName).delete();
                    selectedFileName = null;
                    selectedSlotUI = null;
                    refreshSaveSlots();
                }
            }
        });

        btnBack.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new MainMenuScreen(game));
            }
        });
        
        btnSmallBack.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new MainMenuScreen(game));
            }
        });
    }

    private void refreshSaveSlots() {
        slotsTable.clear();
        FileHandle saveFolder = Gdx.files.local("saves");
        if (!saveFolder.exists()) {
            saveFolder.mkdirs();
        }
        FileHandle[] files = saveFolder.list(".json");
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy.MM.dd, HH:mm");
        Json json = new Json();
        boolean hasSaves = false;

        for (final FileHandle file : files) {
            if (file.name().startsWith("save_")) {
                GameStateSave tempSave = null;
                try {
                    // Megpróbáljuk beolvasni a fájlt
                    tempSave = json.fromJson(GameStateSave.class, file.readString());
                } catch (Exception e) {
                    // Ha sérült a fájl, logoljuk a hibát, és ÁTUGRUNK a következő fájlra
                    Gdx.app.error("LoadGame", "Sérült mentés fájl átugrása: " + file.name());
                    continue; 
                }
                
                hasSaves = true;
                String gameName = tempSave.playerName != null ? tempSave.playerName : "Ismeretlen";
                int currentMoney = tempSave.money;
                
                String gameDateStr = "Ismeretlen";
                if (tempSave.currentYear > 0) {
                    // Két számjegyes formátum a hónapnak és napnak (pl. 2026.04.01)
                    gameDateStr = String.format("%04d.%02d.%02d", tempSave.currentYear, tempSave.currentMonth, tempSave.currentDay);
                }

                String fileDateStr = sdf.format(new Date(file.lastModified()));
                
                // Átadjuk az adatokat a slot létrehozónak
                final Table slot = createSaveSlot(
                    file.name().toUpperCase().replace(".JSON", ""), 
                    fileDateStr, 
                    gameName, 
                    currentMoney,
                    gameDateStr
                );
                
                //Kijelölési logika rákattintáskor
                slot.addListener(new ClickListener() {
                    @Override
                    public void clicked(InputEvent event, float x, float y) {
                        // Előző kijelölés alaphelyzetbe állítása
                        if (selectedSlotUI != null) {
                            selectedSlotUI.setBackground(skin.newDrawable("black_pixel"));
                        }
                        
                        // Új kijelölés rögzítése
                        selectedFileName = file.name();
                        selectedSlotUI = slot;
                        
                        // Vizuális visszajelzés: Sárga keret
                        slot.setBackground(skin.newDrawable("white_pixel", Color.YELLOW));
                    }
                });
                slotsTable.add(slot).pad(15);
                if (slotsTable.getCells().size % 3 == 0) slotsTable.row(); // 3 oszlopos tördelés megtartása
            }
        }

        if (!hasSaves) {
            Label noSaves = new Label("NINCSENEK MENTÉSEK", skin, "title");
            noSaves.setColor(Color.RED);
            slotsTable.add(noSaves).colspan(3).center();
        }
    }

    private Table createSaveSlot(String fileName, String date, String gameName, int money, String gameDate) {
        Table slot = new Table();
        slot.setBackground(skin.newDrawable("black_pixel")); 
        slot.pad(2);
        
        Table inner = new Table();
        inner.setBackground(skin.newDrawable("white_pixel", Color.valueOf("#dddddd")));
        
        // Felső rész: Fájlnév (pl. SAVE_1)
        inner.add(new Label(fileName, skin, "default")).pad(10).row();
        
        // KÖZÉPSŐ RÉSZ: Adatok az "Állapot-kép" helyett
        Table infoTable = new Table();
        infoTable.setBackground(skin.newDrawable("white_pixel", Color.WHITE));
        
        Label nameLabel = new Label(gameName, skin, "default");
        nameLabel.setColor(Color.DARK_GRAY);
        
        Label moneyLabel = new Label(money + " HUF", skin, "default");
        moneyLabel.setColor(Color.valueOf("#2d5a27")); // Zöldes szín a pénznek

        Label dateLabel = new Label(gameDate, skin, "default");
        dateLabel.setColor(Color.valueOf("#004c8c")); // Kékes szín a dátumnak
        
        infoTable.add(new Label("NÉV:", skin, "small")).row();
        infoTable.add(nameLabel).padBottom(15).row();
        infoTable.add(new Label("TOKE:", skin, "small")).row();
        infoTable.add(moneyLabel).padBottom(10).row();
        infoTable.add(new Label("JÁTÉK DÁTUM:", skin, "small")).row();
        infoTable.add(dateLabel);
        
        inner.add(infoTable).size(200, 230).pad(10).row();
        
        // Alsó rész: Dátum
        inner.add(new Label("Ideje: " + date, skin, "small")).pad(5).row();
        
        slot.add(inner);
        return slot;
    }

    private void loadSelectedGame(String fileName) {
        FileHandle file = Gdx.files.local("saves/" + fileName);
        if (file.exists()) {
            try {
                Json json = new Json();
                GameStateSave save = json.fromJson(GameStateSave.class, file.readString());
                
                String loadedName = (save.playerName != null && !save.playerName.isEmpty()) 
                                ? save.playerName 
                                : "Player";

                // Fontos: a Game2-nek átadjuk a fájlnevet, hogy tudja, hova kell mentenie!
                Game2 game2 = new Game2(game.batch, game.shapeRenderer, loadedName, save.money, fileName);
                game2.loadFromSave(save);
                
                game.setScreen(new GameScreen(game, game2));
            } catch (Exception e) {
                Gdx.app.error("LoadGame", "Hiba a betoltesnel", e);
            }
        }
    }

    private void createSkin() {
        skin = new Skin();
        BitmapFont font = new BitmapFont();
        skin.add("default", font);

        // Különböző méretű fontok
        BitmapFont titleFont = new BitmapFont();
        titleFont.getData().setScale(2.5f);
        skin.add("title-font", titleFont);
        
        BitmapFont smallFont = new BitmapFont();
        smallFont.getData().setScale(0.8f);
        skin.add("small-font", smallFont);

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        skin.add("white_pixel", new Texture(pixmap));
        
        pixmap.setColor(Color.BLACK);
        pixmap.fill();
        skin.add("black_pixel", new Texture(pixmap));
        pixmap.dispose();

        Label.LabelStyle titleStyle = new Label.LabelStyle(skin.getFont("title-font"), Color.BLACK);
        skin.add("title", titleStyle);

        Label.LabelStyle defaultStyle = new Label.LabelStyle(skin.getFont("default"), Color.BLACK);
        skin.add("default", defaultStyle);
        
        Label.LabelStyle smallStyle = new Label.LabelStyle(skin.getFont("small-font"), Color.DARK_GRAY);
        skin.add("small", smallStyle);

        TextButton.TextButtonStyle btnStyle = new TextButton.TextButtonStyle();
        btnStyle.up = skin.newDrawable("white_pixel", Color.LIGHT_GRAY);
        btnStyle.down = skin.newDrawable("white_pixel", Color.GRAY);
        btnStyle.font = skin.getFont("default");
        btnStyle.fontColor = Color.BLACK;
        skin.add("default", btnStyle);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.act(delta);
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