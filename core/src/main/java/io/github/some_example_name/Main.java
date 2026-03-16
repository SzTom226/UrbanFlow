package io.github.some_example_name;

import com.badlogic.gdx.Game;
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