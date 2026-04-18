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
import io.github.some_example_name.Offer.Offer;
import io.github.some_example_name.OfferState;
import io.github.some_example_name.Tile;
import io.github.some_example_name.VehicleType.Vehicle;
import io.github.some_example_name.Map;
import java.util.ArrayList;

public class MineScreen {
    private Stage stage;
    private Skin skin;
    private boolean visible = false;
    private Runnable onClose;
    private Player player;
    private ArrayList<Offer> offers;
    private Map map;
    private String screenTitle;
    private Texture backgroundTexture;
    private Offer selectedOffer = null; // Tároljuk, melyik ajánlatot választotta ki

    public MineScreen(Skin skin, Player player, ArrayList<Offer> offers, Map map, Runnable onClose, String screenTitle) {
        this.skin = skin;
        this.player = player;
        this.offers = offers;
        this.map = map;
        this.onClose = onClose;
        this.screenTitle = screenTitle;
        this.stage = new Stage(new ScreenViewport());

        // Fekete áttetsző háttér (mint a GarageScreen-ben)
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
        Label title = new Label(screenTitle, skin);
        title.setFontScale(1.8f);
        content.add(title).colspan(3).padBottom(30).row();

        if (selectedOffer == null) {
            // --- 1. LÉPÉS: AJÁNLATOK LISTÁZÁSA ---
            content.add(new Label("--- ELÉRHETŐ SZÁLLÍTMÁNYOK ---", skin)).colspan(3).padBottom(15).row();

            if (offers == null || offers.isEmpty()) {
                content.add(new Label("Nincsenek elérhető ajánlatok.", skin)).colspan(3).padBottom(15).row();
            } else {
                for (final Offer offer : offers) {
                    String cargoName = offer.getCargoType().getClass().getSimpleName();
                    String details = cargoName + " – jutalom: " + offer.getReward() + " HUF";
                    content.add(new Label(details, skin)).left().expandX().padBottom(10);
                    
                    TextButton selectBtn = new TextButton("Kiválasztás", skin);
                    if (offer.getState() != null && offer.getState() != OfferState.UNDELIVERED) {
                        selectBtn.setDisabled(true);
                        selectBtn.setColor(0.5f, 0.5f, 0.5f, 1);
                    }
                    selectBtn.addListener(new ClickListener() {
                        @Override
                        public void clicked(InputEvent event, float x, float y) {
                            if (offer.getState() == OfferState.UNDELIVERED) {
                                selectedOffer = offer;
                                refreshUI(); // Frissítünk, hogy jöhessen a járműválasztás
                            }
                        }
                    });
                    content.add(selectBtn).size(150, 40).padBottom(10).row();
                }
            }
        } else {
            // --- 2. LÉPÉS: JÁRMŰ HOZZÁRENDELÉSE ---
            String selectedCargo = selectedOffer.getCargoType().getClass().getSimpleName();
            content.add(new Label("Kiválasztva: " + selectedCargo, skin)).colspan(3).row();
            content.add(new Label("Válassz egy alkalmas járművet a flottádból:", skin)).colspan(3).padBottom(20).row();

            if (player.getMyVehicles().isEmpty()) {
                content.add(new Label("Nincs járműved a flotta listában!", skin)).colspan(3).row();
            }

            for (final Vehicle v : player.getMyVehicles()) {
                String status = "";
                if (v.getFulfillment() < 40) {
                    status = " (SZERVIZ SZÜKSÉGES)";
                } else if (v.hasAssignment()) {
                    status = " (dolgozik)";
                }
                content.add(new Label(v.getName() + " - " + (int)v.getFulfillment() + "%" + status, skin)).left().expandX();

                TextButton assignBtn = new TextButton("Hozzárendel", skin);
                
                // Ellenőrizzük a kompatibilitást és az állapotot
                if (v.getCategory() != selectedOffer.getCargoType().getRequiredVehicleCategory()
                        || v.getFulfillment() < 40
                        || v.hasAssignment()) {
                    assignBtn.setDisabled(true);
                    assignBtn.setColor(0.5f, 0.5f, 0.5f, 1);                }

                if (v.getFulfillment() < 40) {
                    content.add(new Label("Karbantartás szükséges (40% alatt)", skin)).colspan(3).left().row();
                }

                assignBtn.addListener(new ClickListener() {
                    @Override
                    public void clicked(InputEvent event, float x, float y) {
                        if (!assignBtn.isDisabled()) {
                            if (selectedOffer.getTo() == null) {
                                Tile destination = map.getRandomFactory();
                                if (destination != null) {
                                    selectedOffer.setTo(destination);
                                }
                            }
                            ArrayList<Vector2> route = map.buildPathBetween(selectedOffer.getFrom(), selectedOffer.getTo());
                            if (route.isEmpty()) {
                                Gdx.app.log("MineScreen", "Nem található útvonal a szállításhoz.");
                                return;
                            }
                            v.assignOffer(selectedOffer, route);
                            Gdx.app.log("MineScreen", "Hozzárendelve: " + v.getName() + " -> " + selectedOffer.getTo().getTypeName());
                            selectedOffer = null; // Reset
                            hide(); 
                        }
                    }
                });
                content.add(assignBtn).size(150, 40).padBottom(5).row();
            }

            TextButton backBtn = new TextButton("< Vissza az ajánlatokhoz", skin);
            backBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    selectedOffer = null;
                    refreshUI();
                }
            });
            content.add(backBtn).colspan(3).padTop(20).row();
        }

        content.add(new Label("ESC: Bezárás", skin)).colspan(3).padTop(40).row();

        root.add(content);
        stage.addActor(root);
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
        selectedOffer = null; // Minden megnyitásnál tiszta lappal indulunk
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
    }
}