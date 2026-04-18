package io.github.some_example_name;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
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
import io.github.some_example_name.VehicleType.Truck; // Fontos import!
import io.github.some_example_name.VehicleType.Vehicle;

import java.util.ArrayList;

public class GarageScreen {
    private Stage stage;
    private Skin skin;
    private boolean visible = false;
    private Runnable onClose;
    private Player player;
    private Texture backgroundTexture;
    private Texture busTexture;
    private Texture truckTexture;

    public GarageScreen(Skin skin, Player player, Runnable onClose) {
        this.skin = skin;
        this.player = player;
        this.onClose = onClose;
        this.stage = new Stage(new ScreenViewport());
        
        this.busTexture = new Texture("bus.png");
        this.truckTexture = new Texture("truck.jpg");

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
        
        // --- IKARUS SOR ---
        addShopItem(content, "Ikarus 260", 5000, busTexture, false);
        // --- IFA SOR ---
        addShopItem(content, "IFA W50", 7500, truckTexture, true);

        content.add(new Label(" ", skin)).colspan(3).pad(15).row();

        // --- SAJÁT FLOTTA ---
        content.add(new Label("--- SAJÁT FLOTTA ---", skin)).colspan(3).padBottom(15).row();
        
        if (player.getMyVehicles().isEmpty()) {
            content.add(new Label("A garázsod jelenleg üres.", skin)).colspan(3).row();
        } else {
            for (final Vehicle v : player.getMyVehicles()) {
                // Dinamikus kép: ha Truck, akkor truckTexture, különben busTexture
                Texture currentTex = (v instanceof Truck) ? truckTexture : busTexture;
                Image myVehImg = new Image(currentTex);
                content.add(myVehImg).size(50, 50).padRight(10);

                String info = v.getName() + "\nÁllapot: " + (int)v.getFulfillment() + "%";
                Label infoLabel = new Label(info, skin);
                content.add(infoLabel).left().expandX();

                Table actionTable = new Table();
                
                // JAVÍTÁS
                final int rCost = v.getRepairPrice();
                TextButton repairBtn = new TextButton("Javítás (" + rCost + "$)", skin);
                if (v.getFulfillment() >= 100) repairBtn.setDisabled(true);
                repairBtn.addListener(new ClickListener() {
                    @Override
                    public void clicked(InputEvent event, float x, float y) {
                        if (player.getMoney() >= rCost && v.getFulfillment() < 100) {
                            player.getWallet().spendMoney(rCost);
                            v.repair();
                            refreshUI();
                        }
                    }
                });
                actionTable.add(repairBtn).size(140, 30).padBottom(2).row();

                // ELADÁS
                final int sellPrice = (int)(v.getBuyPrice() * 0.7f);
                TextButton sellBtn = new TextButton("Eladás (" + sellPrice + "$)", skin);
                sellBtn.setColor(1, 0.5f, 0.5f, 1);
                sellBtn.addListener(new ClickListener() {
                    @Override
                    public void clicked(InputEvent event, float x, float y) {
                        player.getWallet().addIncome(sellPrice);
                        player.getMyVehicles().remove(v);
                        refreshUI();
                    }
                });
                actionTable.add(sellBtn).size(140, 30);

                content.add(actionTable).row();
            }
        }

        content.add(new Label("ESC: Bezárás", skin)).colspan(3).padTop(40).row();
        root.add(content);
        stage.addActor(root);
    }

    // Segédmetódus a bolt elemeihez, hogy ne ismételjük a kódot
    private void addShopItem(Table table, final String name, final int price, Texture tex, final boolean isTruck) {
        Image img = new Image(tex);
        table.add(img).size(64, 64).padRight(10);
        table.add(new Label(name + " [" + price + "$]", skin)).left().expandX();

        TextButton buyBtn = new TextButton("Vásárlás", skin);
        buyBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (player.getMoney() >= price) {
                    player.getWallet().spendMoney(price);
                    ArrayList<Vector2> defaultPath = new ArrayList<>();
                    defaultPath.add(new Vector2(12 * Map.TILE_SIZE + Map.TILE_SIZE / 2f, 15 * Map.TILE_SIZE + Map.TILE_SIZE / 2f));
                    if (isTruck) {
                        player.addVehicle(new Truck(defaultPath, player));
                    } else {
                        player.addVehicle(new Bus(defaultPath, player));
                    }
                    refreshUI();
                }
            }
        });
        table.add(buyBtn).size(120, 40).padBottom(5).row();
    }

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
        Gdx.input.setInputProcessor(null); // Ne felejtsd el levenni az inputot!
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
        truckTexture.dispose();
    }
}