package io.github.some_example_name;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import io.github.some_example_name.Offer.Offer;
import io.github.some_example_name.OfferState;
import io.github.some_example_name.VehicleType.Vehicle;
import java.util.ArrayList;

public class FactoryScreen {
    private Stage stage;
    private Skin skin;
    private boolean visible = false;
    private Runnable onClose;
    private Player player;
    private Factory factory;
    private Map map;
    private Texture backgroundTexture;
    private Offer selectedOffer = null;

    public FactoryScreen(Skin skin, Player player, Factory factory, Map map, Runnable onClose) {
        this.skin = skin;
        this.player = player;
        this.factory = factory;
        this.map = map;
        this.onClose = onClose;
        this.stage = new Stage(new ScreenViewport());

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(0, 0, 0, 0.85f);
        pixmap.fill();
        backgroundTexture = new Texture(pixmap);
        pixmap.dispose();

        refreshUI();
    }

    private ArrayList<Offer> getAvailableCityNeeds() {
        ArrayList<Offer> result = new ArrayList<>();
        for (City city : map.getCities()) {
            for (Offer demand : city.getDemandOffers()) {
                if (demand.getState() == OfferState.UNDELIVERED) {
                    result.add(demand);
                }
            }
        }
        return result;
    }

    public void refreshUI() {
        stage.clear();
        Table root = new Table();
        root.setFillParent(true);
        root.setBackground(new TextureRegionDrawable(new TextureRegion(backgroundTexture)));

        Table content = new Table();
        content.pad(20);

        Label title = new Label("Gyár - Termékek és városigények", skin);
        title.setFontScale(1.8f);
        content.add(title).colspan(2).padBottom(20).row();

        Label factoryLabel = new Label("Gyár helye: " + factory.getX() + ", " + factory.getY(), skin);
        content.add(factoryLabel).colspan(2).padBottom(15).row();

        if (selectedOffer == null) {
            content.add(new Label("Válassz egy városigényt:", skin)).colspan(2).padBottom(15).row();
            ArrayList<Offer> needs = getAvailableCityNeeds();
            if (needs.isEmpty()) {
                content.add(new Label("Jelenleg nincs elérhető városi igény.", skin)).colspan(2).padBottom(15).row();
            } else {
                for (final Offer demand : needs) {
                    City city = (City) demand.getTo();
                    String details = city.getCityName() + " - "
                            + demand.getCargoType().getClass().getSimpleName()
                            + " x" + demand.getCargoType().getQuantity()
                            + " — jutalom: " + demand.getReward() + " HUF";
                    content.add(new Label(details, skin)).left().expandX().padBottom(10);

                    TextButton selectBtn = new TextButton("Kiválaszt", skin);

                    if (!demand.isRouteValid(map)) {
                        selectBtn.setDisabled(true);
                        selectBtn.setColor(0.5f, 0.5f, 0.5f, 1);
                    } else {
                        selectBtn.addListener(new ClickListener() {
                            @Override
                            public void clicked(InputEvent event, float x, float y) {
                                selectedOffer = demand;
                                refreshUI();
                            }
                        });
                    }
                    content.add(selectBtn).size(140, 40).padBottom(10).row();
                }
            }
        } else {
            content.add(new Label("Kiválasztott cél: " + ((City)selectedOffer.getTo()).getCityName(), skin)).colspan(2).padBottom(15).row();
            content.add(new Label("Válassz egy kamiont:", skin)).colspan(2).padBottom(15).row();

            boolean hasTruck = false;
            for (final Vehicle v : player.getMyVehicles()) {
                if (v.getCategory() == selectedOffer.getCargoType().getRequiredVehicleCategory()) {
                    hasTruck = true;
                    String status = v.hasAssignment() ? " (dolgozik)" : "";
                    content.add(new Label(v.getName() + " - " + (int)v.getFulfillment() + "%" + status, skin)).left().expandX().padBottom(10);

                    TextButton assignBtn = new TextButton("Küldés", skin);
                    if (v.hasAssignment() || v.getFulfillment() < 40) {
                        assignBtn.setDisabled(true);
                        assignBtn.setColor(0.5f, 0.5f, 0.5f, 1);
                    }
                    assignBtn.addListener(new ClickListener() {
                        @Override
                        public void clicked(InputEvent event, float x, float y) {
                            ArrayList<Vector2> route = map.buildPathBetween(factory, selectedOffer.getTo());
                            if (route.isEmpty()) {
                                Gdx.app.log("FactoryScreen", "Nincs útvonal a gyár és a város között.");
                                return;
                            }
                            v.assignOffer(selectedOffer, route);
                            selectedOffer = null;
                            hide();
                        }
                    });
                    content.add(assignBtn).size(140, 40).padBottom(10).row();
                }
            }
            if (!hasTruck) {
                content.add(new Label("Nincs megfelelő teherautód.", skin)).colspan(2).padBottom(15).row();
            }

            TextButton backBtn = new TextButton("Vissza", skin);
            backBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    selectedOffer = null;
                    refreshUI();
                }
            });
            content.add(backBtn).colspan(2).size(140, 40).padTop(20).row();
        }

        content.add(new Label("ESC: Bezárás", skin)).colspan(2).padTop(30).row();
        root.add(content).expand().fill();
        stage.addActor(root);
    }

    public void update() {
        if (!visible) return;
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) hide();
        stage.act(Gdx.graphics.getDeltaTime());
    }

    public void render() {
        if (!visible) return;
        stage.draw();
    }

    public void show() {
        visible = true;
        refreshUI();
        Gdx.input.setInputProcessor(stage);
    }

    public void hide() {
        visible = false;
        selectedOffer = null;
        Gdx.input.setInputProcessor(null);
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
