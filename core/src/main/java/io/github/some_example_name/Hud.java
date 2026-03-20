package io.github.some_example_name;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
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
import com.badlogic.gdx.scenes.scene2d.ui.ImageButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.viewport.StretchViewport;

public class Hud {
    private final Stage stage;
    private final Skin skin;
    private final Player player;
    private final Label moneyLabel;
    private final Label dateLabel;

    public Hud(float width, float height, Player player) {
        this.player = player;
        stage = new Stage(new StretchViewport(width, height));
        skin = new Skin();

        BitmapFont defaultFont = new BitmapFont();
        defaultFont.getData().setScale(1.2f);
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
        btnStyle.up = skin.newDrawable("white", Color.valueOf("#333333"));
        btnStyle.down = skin.newDrawable("white", Color.valueOf("#555555"));
        btnStyle.over = skin.newDrawable("white", Color.valueOf("#444444"));
        btnStyle.font = skin.getFont("default");
        btnStyle.fontColor = Color.WHITE;
        skin.add("default", btnStyle);

        // Alsó HUD tábla
        Table bottomHud = new Table();
        bottomHud.setPosition(0, 0);
        bottomHud.setWidth(width);
        bottomHud.setHeight(120); // fix alsó sáv magasság
        bottomHud.bottom().left();
        bottomHud.pad(8);
        bottomHud.setBackground(skin.newDrawable("white", 0.15f, 0.15f, 0.15f, 0.8f));

        // Logo (ha van) + tőke/dátum
        Texture logoTex = null;
        try {
            logoTex = new Texture("Urban_Flow_logo_edited.png");
        } catch (Exception e) {
            // nincs logo
        }

        Table infoTable = new Table();
        moneyLabel = new Label("Tőke: " + player.getMoney() + " HUF", skin);
        dateLabel = new Label("Dátum: 2026.02.01", skin);
        infoTable.add(moneyLabel).left().row();
        infoTable.add(dateLabel).left();

        if (logoTex != null) {
            Image logo = new Image(logoTex);
            logo.setScaling(com.badlogic.gdx.utils.Scaling.fit);
            bottomHud.add(logo).width(150).height(50).padRight(20).left();
        } else {
            bottomHud.add(new Label("URBAN FLOW", skin)).padRight(20).left();
        }

        // Ikon gombok és menü gombok létrehozása
        TextureRegionDrawable undoDrawable = loadIcon("undo.png");
        TextureRegionDrawable redoDrawable = loadIcon("redo.png");
        TextureRegionDrawable garbageDrawable = loadIcon("garbage.png");
        TextureRegionDrawable pencilDrawable = loadIcon("pencil.png");
        TextureRegionDrawable notepadDrawable = loadIcon("notepad.png");
        TextureRegionDrawable graphDrawable = loadIcon("graph.png");
        TextureRegionDrawable pauseDrawable = loadIcon("pause.png");
        TextureRegionDrawable playDrawable = loadIcon("start.png");
        TextureRegionDrawable doubleSpeedDrawable = loadIcon("double_spped.png");
        TextureRegionDrawable quadrupleSpeedDrawable = loadIcon("quadruple_speed.png");

        ImageButton btnUndo = createImageButton(undoDrawable, "↶");
        ImageButton btnRedo = createImageButton(redoDrawable, "↷");
        ImageButton btnGarbage = createImageButton(garbageDrawable, "🗑");
        ImageButton btnPencil = createImageButton(pencilDrawable, "✏");
        ImageButton btnNotepad = createImageButton(notepadDrawable, "📝");
        ImageButton btnGraph = createImageButton(graphDrawable, "📈");
        ImageButton btnPause = createImageButton(pauseDrawable, "||");
        ImageButton btnPlay = createImageButton(playDrawable, ">");
        ImageButton btnDoubleSpeed = createImageButton(doubleSpeedDrawable, ">>");
        ImageButton btnQuadSpeed = createImageButton(quadrupleSpeedDrawable, ">>>");

        TextButton btnSave = new TextButton("MENTÉS", skin);
        TextButton btnLoad = new TextButton("BETÖLTÉS", skin);
        TextButton btnSettings = new TextButton("BEÁLLÍTÁS", skin);
        TextButton btnMainMenu = new TextButton("KILÉPÉS A FŐMENÜBE", skin);
        TextButton btnExit = new TextButton("KILÉPÉS A JÁTÉKBÓL", skin);

        // Két sor információ+ikonok+gombok elrendezése
        Table row1 = new Table(); // Tőke + 6 ikon + Mentés/Betöltés/Beállítás
        row1.left();
        row1.add(moneyLabel).padRight(20);

        row1.add(btnUndo).size(50,40).pad(3);
        row1.add(btnRedo).size(50,40).pad(3);
        row1.add(btnGarbage).size(50,40).pad(3);
        row1.add(btnPencil).size(50,40).pad(3);
        row1.add(btnNotepad).size(50,40).pad(3);
        row1.add(btnGraph).size(50,40).pad(3);

        row1.add(btnSave).width(120).height(45).pad(4);
        row1.add(btnLoad).width(120).height(45).pad(4);
        row1.add(btnSettings).width(120).height(45).pad(4);

        Table row2 = new Table(); // Dátum + 4 ikon + kilépések
        row2.left();
        row2.add(dateLabel).padRight(20);

        row2.add(btnPause).size(50,40).pad(3);
        row2.add(btnPlay).size(50,40).pad(3);
        row2.add(btnDoubleSpeed).size(50,40).pad(3);
        row2.add(btnQuadSpeed).size(50,40).pad(3);

        row2.add(btnMainMenu).width(180).height(45).pad(4);
        row2.add(btnExit).width(180).height(45).pad(4);

        bottomHud.add(row1).expandX().fillX().colspan(2).left();
        bottomHud.row();
        bottomHud.add(row2).expandX().fillX().colspan(2).left();

        // Kattintáskezelők ikonokhoz

        // Kattintáskezelők ikonokhoz
        btnUndo.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                System.out.println("UNDO clicked");
            }
        });
        btnRedo.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                System.out.println("REDO clicked");
            }
        });
        btnGarbage.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                System.out.println("GARBAGE clicked");
            }
        });
        btnPencil.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                System.out.println("PENCIL clicked");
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
            @Override public void clicked(InputEvent event, float x, float y) {
                System.out.println("PAUSE clicked");
            }
        });
        btnPlay.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                System.out.println("PLAY clicked");
            }
        });
        btnDoubleSpeed.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                System.out.println("Double speed clicked");
            }
        });
        btnQuadSpeed.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                System.out.println("Quadruple speed clicked");
            }
        });

        // Kattintáskezelők szöveges gombokhoz
        btnSave.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                System.out.println("MENTÉS -> TODO");
            }
        });
        btnLoad.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                System.out.println("BETÖLTÉS -> TODO");
            }
        });
        btnSettings.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                System.out.println("BEÁLLÍTÁS -> TODO");
            }
        });
        btnMainMenu.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                System.out.println("KILÉPÉS A FŐMENÜBE -> TODO");
            }
        });
        btnExit.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                Gdx.app.exit();
            }
        });

        stage.addActor(bottomHud);
    }

    public Stage getStage() {
        return stage;
    }

    public void act(float delta) {
        moneyLabel.setText("Tőke: " + player.getMoney() + " HUF");
        dateLabel.setText("Dátum: 2026.02.01");
        stage.act(delta);
    }

    public void draw() {
        stage.draw();
    }

    public void dispose() {
        stage.dispose();
        skin.dispose();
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
}