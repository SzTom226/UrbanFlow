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
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import io.github.some_example_name.Tile;
import io.github.some_example_name.Offer.RouteOffer;
import io.github.some_example_name.OfferState;
import io.github.some_example_name.VehicleType.Bus;
import io.github.some_example_name.VehicleType.Vehicle;

import java.util.ArrayList;

public class StopScreen {
    private Stage stage;
    private Skin skin;
    private boolean visible = false;
    private Runnable onClose;
    private Player player;
    private Stop stop;
    private Map map;
    private Texture backgroundTexture;
    private ArrayList<RouteOffer> availableOffers;
    private RouteOffer selectedOffer = null;

    public StopScreen(Skin skin, Player player, Stop stop, Map map, Runnable onClose) {
        this.skin = skin;
        this.player = player;
        this.stop = stop;
        this.map = map;
        this.onClose = onClose;
        this.stage = new Stage(new ScreenViewport());
        this.availableOffers = new ArrayList<>();

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(0, 0, 0, 0.85f);
        pixmap.fill();
        backgroundTexture = new Texture(pixmap);
        pixmap.dispose();

        initOffers();
        refreshUI();
    }

    private void initOffers() {
        ArrayList<Tile> stops = map.getStops();
        if (stops.size() >= 3) {
            // Route 1: Stop 0 -> Stop 1 -> Stop 2 -> Stop 0 (5 offertet ugyanerre)
            ArrayList<Vector2> route1 = map.buildRouteThroughStops(stops.get(0), stops.get(1), stops.get(2), stops.get(0));
            ArrayList<Vector2> points1 = buildStopPoints(stops.get(0), stops.get(1), stops.get(2));
            for (int i = 0; i < 5; i++) {
                availableOffers.add(new RouteOffer("Városi kör #" + (i+1), route1, points1, 200, 20));
            }

            // Route 2: Stop 1 -> Stop 2 -> Stop 0 -> Stop 1 (5 offertet)
            ArrayList<Vector2> route2 = map.buildRouteThroughStops(stops.get(1), stops.get(2), stops.get(0), stops.get(1));
            ArrayList<Vector2> points2 = buildStopPoints(stops.get(1), stops.get(2), stops.get(0));
            for (int i = 0; i < 5; i++) {
                availableOffers.add(new RouteOffer("Belvárosi járat #" + (i+1), route2, points2, 250, 20));
            }

            // Route 3: Stop 0 -> Stop 2 -> Stop 0 (5 offertet)
            ArrayList<Vector2> route3 = map.buildRouteThroughStops(stops.get(0), stops.get(2), stops.get(0));
            ArrayList<Vector2> points3 = buildStopPoints(stops.get(0), stops.get(2));
            for (int i = 0; i < 5; i++) {
                availableOffers.add(new RouteOffer("Közeli megállók kör #" + (i+1), route3, points3, 150, 20));
            }

            // Route 4: Stop 1 -> Stop 0 -> Stop 1 (5 offertet)
            ArrayList<Vector2> route4 = map.buildRouteThroughStops(stops.get(1), stops.get(0), stops.get(1));
            ArrayList<Vector2> points4 = buildStopPoints(stops.get(1), stops.get(0));
            for (int i = 0; i < 5; i++) {
                availableOffers.add(new RouteOffer("Periféria járat #" + (i+1), route4, points4, 180, 20));
            }
        }
    }

    private ArrayList<Vector2> buildStopPoints(Tile... stopTiles) {
        ArrayList<Vector2> points = new ArrayList<>();
        for (Tile stop : stopTiles) {
            points.add(new Vector2(stop.getX() * Map.TILE_SIZE + Map.TILE_SIZE / 2f,
                    stop.getY() * Map.TILE_SIZE + Map.TILE_SIZE / 2f));
        }
        return points;
    }

    public void show() {
        visible = true;
        Gdx.input.setInputProcessor(stage);
    }

    public void hide() {
        visible = false;
        selectedOffer = null;
        Gdx.input.setInputProcessor(null);
        if (onClose != null) onClose.run();
    }

    public void refreshUI() {
        stage.clear();
        Table root = new Table();
        root.setFillParent(true);
        root.setBackground(new TextureRegionDrawable(new TextureRegion(backgroundTexture)));

        Table content = new Table();
        content.pad(20);

        Label title = new Label("MEGÁLLÓ - Buszfeladatok", skin);
        title.setFontScale(1.8f);
        content.add(title).colspan(2).padBottom(30).row();

        // Ha nincs kiválasztott offer, a listát mutatjuk
        if (selectedOffer == null) {
            Label offerLabel = new Label("Elérhető munkák:", skin);
            offerLabel.setFontScale(1.2f);
            content.add(offerLabel).colspan(2).padBottom(15).row();

            if (availableOffers.isEmpty()) {
                content.add(new Label("Nincsenek munkák.", skin)).colspan(2).padBottom(15).row();
            } else {
                for (final RouteOffer offer : availableOffers) {
                    String info = offer.getName() + " (" + offer.getRewardPerLoop() + " HUF/kör)";
                    TextButton selectBtn = new TextButton("Kiválaszt", skin);
                    selectBtn.addListener(new ClickListener() {
                        @Override
                        public void clicked(InputEvent event, float x, float y) {
                            selectedOffer = offer;
                            refreshUI();
                        }
                    });
                    content.add(new Label(info, skin)).left().expandX().padBottom(10);
                    content.add(selectBtn).width(120).height(40).padBottom(10).row();
                }
            }
        } else {
            // Kiválasztott offer után a buszok listája
            Label selectedLabel = new Label("Kiválasztott munka: " + selectedOffer.getName(), skin);
            selectedLabel.setFontScale(1.3f);
            content.add(selectedLabel).colspan(2).padBottom(20).row();

            Label busLabel = new Label("Elérhető buszok:", skin);
            busLabel.setFontScale(1.2f);
            content.add(busLabel).colspan(2).padBottom(15).row();

            boolean hasBus = false;
            for (final Vehicle v : player.getMyVehicles()) {
                if (v instanceof Bus) {
                    hasBus = true;
                    String status = "";
                    if (v.getFulfillment() < 40) {
                        status = " (SZERVIZ SZÜKSÉGES)";
                    } else if (((Bus) v).hasRouteAssignment()) {
                        status = " (dolgozik)";
                    }
                    content.add(new Label(v.getName() + " - " + (int)v.getFulfillment() + "%" + status, skin)).left().expandX().padBottom(5);

                    TextButton assignBtn = new TextButton("Hozzárendel", skin);

                    if (v.getFulfillment() < 40 || ((Bus) v).hasRouteAssignment()) {
                        assignBtn.setDisabled(true);
                        assignBtn.setColor(0.5f, 0.5f, 0.5f, 1);
                    } else {
                        assignBtn.addListener(new ClickListener() {
                            @Override
                            public void clicked(InputEvent event, float x, float y) {
                                ((Bus) v).assignRoute(selectedOffer);
                                Gdx.app.log("StopScreen", "Busz munka: " + selectedOffer.getName());
                                hide();
                            }
                        });
                    }
                    content.add(assignBtn).width(120).height(40).padBottom(5).row();
                }
            }

            if (!hasBus) {
                content.add(new Label("Nincsenek buszok a flottában!", skin)).colspan(2).padBottom(15).row();
            }

            TextButton backBtn = new TextButton("Vissza", skin);
            backBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    selectedOffer = null;
                    refreshUI();
                }
            });
            content.add(backBtn).colspan(2).width(150).height(40).padTop(20).row();
        }

        TextButton closeBtn = new TextButton("Bezár", skin);
        closeBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                hide();
            }
        });
        content.add(closeBtn).colspan(2).width(150).height(40).padTop(20).row();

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

    public boolean isVisible() {
        return visible;
    }

    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    public void dispose() {
        stage.dispose();
        backgroundTexture.dispose();
    }
}
