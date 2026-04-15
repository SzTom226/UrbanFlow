package io.github.some_example_name;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.Graphics.DisplayMode;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

public class Main extends Game {
    protected static final String INSTANCE = null;
    public SpriteBatch batch;
    public ShapeRenderer shapeRenderer;

    @Override
    public void create() {
        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();

        // --- BEÁLLÍTÁSOK BETÖLTÉSE INDÍTÁSKOR ---
        Preferences prefs = Gdx.app.getPreferences("UrbanFlowSettings");
        
        // 1. FPS limit beállítása (Ha nincs mentve, 60 lesz az alapértelmezett)
        float savedFps = prefs.getFloat("max_fps", 60f);
        Gdx.graphics.setForegroundFPS((int)savedFps);
        
        // 2. Teljes képernyős mód beállítása (Ha nincs mentve, ablakos mód marad)
        boolean isFullscreen = prefs.getBoolean("fullscreen", false);
        if (isFullscreen) {
            DisplayMode currentMode = Gdx.graphics.getDisplayMode();
            Gdx.graphics.setFullscreenMode(currentMode);
        } else {
            Gdx.graphics.setWindowedMode(1280, 720); // Alapértelmezett felbontás
        }
        
        // Indításkor a főmenüt töltjük be
        this.setScreen(new MainMenuScreen(this));
    }

    @Override
    public void render() {
        super.render(); //Ez hívja meg az aktuális Screen render() metódusát!
    }

    @Override
    public void dispose() {
        batch.dispose();
        shapeRenderer.dispose();
        if (screen != null) screen.dispose();
    }
}