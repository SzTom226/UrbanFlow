package io.github.some_example_name;

public class Wallet {
    private int money;

    public Wallet(int initialMoney) {
        this.money = initialMoney;
    }

    public int getMoney() {
        return money;
    }

    public void addIncome(int amount) {
        money += amount;
    }

    public void spendMoney(int amount) {
        if (amount <= money) {
            money -= amount;
        } else {
            System.out.println("Not enough money in the wallet!");
        }
    }
}
