package io.github.some_example_name;

public class Player {
    private Wallet wallet;
    public String name;
    //private vehicle Vehicle;
    private Game2 game;

    public Player(int x, int y, String name, Game2 game, int initialMoney) {
        // A pénztárca kezdőértéke paraméterből jön.
        wallet = new Wallet(initialMoney);
        this.name = name;
        this.game = game;
    }

    public Wallet getWallet() {
        return wallet;
    }

    public int getMoney() {
        return wallet.getMoney();
    }
}
