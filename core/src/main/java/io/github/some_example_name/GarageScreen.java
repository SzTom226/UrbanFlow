package io.github.some_example_name;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import io.github.some_example_name.VehicleType.Bus;
import io.github.some_example_name.VehicleType.Vehicle;

public class GarageScreen {
    private Stage stage;
    private Skin skin;
    private boolean visible = false;
    private Runnable onClose;
    private Player player;
    private Texture backgroundTexture;
    private Texture busTexture; // A busz képe

    public GarageScreen(Skin skin, Player player, Runnable onClose) {
        this.skin = skin;
        this.player = player;
        this.onClose = onClose;
        this.stage = new Stage(new ScreenViewport());
        
        // Busz textúra betöltése a UI-hoz
        this.busTexture = new Texture("bus.png");

        // Fekete áttetsző háttér
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(0, 0, 0, 0.85f);
        pixmap.fill();
        backgroundTexture = new Texture(pixmap);
        pixmap.dispose();

        refreshUI();
    }

    public void refreshUI() {
        stage.clear();
        Table root = new Table();
        root.setFillParent(true);
        root.setBackground(new TextureRegionDrawable(new TextureRegion(backgroundTexture)));
        
        Table content = new Table();
        content.pad(20);

        // --- FEJLÉC ---
        Label title = new Label("GARAZS ÉS KERESKEDÉS", skin);
        title.setFontScale(1.8f);
        content.add(title).colspan(3).padBottom(10).row();

        Label moneyLabel = new Label("Pénztárca: " + player.getMoney() + "$", skin);
        moneyLabel.setColor(0.3f, 1f, 0.3f, 1f);
        content.add(moneyLabel).colspan(3).padBottom(30).row();

        // --- BOLT (VÁSÁRLÁS) ---
        content.add(new Label("--- ÚJ JÁRMŰVEK ---", skin)).colspan(3).padBottom(15).row();
        
        // Példa busz adatai
        final String bName = "Ikarus 260";
        final int bPrice = 5000;

        // Kép hozzáadása a bolthoz
        Image shopImg = new Image(busTexture);
        content.add(shopImg).size(64, 64).padRight(10);
        
        content.add(new Label(bName + " [" + bPrice + "$]", skin)).left().expandX();
        
        TextButton buyBtn = new TextButton("Vásárlás", skin);
        buyBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (player.getMoney() >= bPrice) {
                    player.getWallet().spendMoney(bPrice);
                    player.addVehicle(new Bus(null, player)); 
                    refreshUI();
                }
            }
        });
        content.add(buyBtn).size(120, 40).row();

        content.add(new Label(" ", skin)).colspan(3).pad(15).row();

        // --- SAJÁT FLOTTA (SZERVIZ ÉS ELADÁS) ---
        content.add(new Label("--- SAJÁT FLOTTA ---", skin)).colspan(3).padBottom(15).row();
        
        if (player.getMyVehicles().isEmpty()) {
            content.add(new Label("Nincs még buszod.", skin)).colspan(3).row();
        }

        for (int i = 0; i < player.getMyVehicles().size(); i++) {
            final Vehicle v = player.getMyVehicles().get(i);
            
            // Kép a saját buszhoz
            Image myBusImg = new Image(busTexture);
            content.add(myBusImg).size(50, 50).padRight(10);

            // Név és Állapot
            String info = v.getName() + "\nÁllapot: " + v.getFulfillment() + "%";
            Label infoLabel = new Label(info, skin);
            content.add(infoLabel).left().expandX();

            // Gombok (Javítás és Eladás) egy kis belső táblázatban
            Table actionTable = new Table();
            
            // JAVÍTÁS GOMB
            final int rCost = v.getRepairPrice();
            TextButton repairBtn = new TextButton("Javítás (" + rCost + "$)", skin);
            if (v.getFulfillment() >= 100) repairBtn.setDisabled(true);
            repairBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    if (player.getMoney() >= rCost) {
                        player.getWallet().spendMoney(rCost);
                        v.repair();
                        refreshUI();
                    }
                }
            });
            actionTable.add(repairBtn).size(130, 30).padBottom(2).row();

            // ELADÁS GOMB (Vételár 70%-a)
            final int sellPrice = (int)(v.getBuyPrice() * 0.7f);
            TextButton sellBtn = new TextButton("Eladás (" + sellPrice + "$)", skin);
            sellBtn.setColor(1, 0.5f, 0.5f, 1); // Pirosas szín az eladásnak
            
            sellBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    player.getWallet().addIncome(sellPrice);
                    player.getMyVehicles().remove(v); // Törlés a listából
                    refreshUI();
                }
            });
            actionTable.add(sellBtn).size(130, 30);

            content.add(actionTable).row();
        }

        content.add(new Label("ESC: Bezárás", skin)).colspan(3).padTop(40).row();

        root.add(content);
        stage.addActor(root);
    }

    // --- Standard LibGDX metódusok ---
    public void update() {
        if (!visible) return;
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) hide();
    }

    public void render() {
        if (!visible) return;
        stage.act();
        stage.draw();
    }

    public void show() {
        visible = true;
        refreshUI();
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
    
    public void dispose() {
        stage.dispose();
        backgroundTexture.dispose();
        busTexture.dispose();
    }
}