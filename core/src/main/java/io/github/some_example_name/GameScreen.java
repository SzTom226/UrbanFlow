package io.github.some_example_name;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;

public class GameScreen extends ScreenAdapter {
    private final Main game;
    private Game2 game2;

    public GameScreen(Main game, Game2 game2) {
        this.game = game;
        this.game2 = game2;
    }

    @Override
    public void render(float delta) {
        // Háttér törlése
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // 1. Logika frissítése (időmérés, mozgás, stb.)
        game2.act(delta);

        // 2. Kilépés a főmenübe (ha a HUD gombot megnyomták)
        if (game2.consumeMainMenuRequest()) {
            game2.dispose();
            game.setScreen(new MainMenuScreen(game));
            return;
        }

        // 3. Megjelenítés
        // Ez kirajzolja a térképet, a minimapot, a HUD-ot, 
        // ÉS a belső logikája miatt a GarageScreen-t is, ha az látható.
        game2.render();
    }

    @Override
    public void resize(int width, int height) {
        // Nagyon fontos, hogy a HUD és a Garázs mérete is frissüljön, ha átméretezed az ablakot!
        // Ha a Game2-ben nincs resize metódus, adj hozzá egyet, ami hívja a hud.resize és garage.resize-t.
        game2.resize(width, height); 
    }

    @Override
    public void dispose() {
        if (game2 != null) {
            game2.dispose();
            game2 = null;
        }
    }
}