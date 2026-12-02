package models;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Class Player (Subclass dari GameCharacter)
 * Menerapkan Inheritance, Polymorphism, Encapsulation, dan Association (has-a Item).
 */
public class Player extends GameCharacter {
    public static final int SKILL_MP_COST = 15;

    private int mp;
    private int maxMp;
    private int level;
    private int score;
    private boolean isDefending;
    private List<Item> inventory; // Association: Player memiliki koleksi Item
    private Random random;

    public Player(String name) {
        super(name, 100, 18, 5);
        this.maxMp = 40;
        this.mp = 40;
        this.level = 1;
        this.score = 0;
        this.isDefending = false;
        this.random = new Random();

        // Inisialisasi item awal di inventory
        this.inventory = new ArrayList<>();
        this.inventory.add(new Item("Crimson Potion", "HEAL", 35, 3));
        this.inventory.add(new Item("Ember Elixir", "BUFF", 6, 1));
    }

    // --- Getter & Setter ---
    public int getMp() {
        return mp;
    }

    public void setMp(int mp) {
        if (mp < 0) {
            this.mp = 0;
        } else if (mp > this.maxMp) {
            this.mp = this.maxMp;
        } else {
            this.mp = mp;
        }
    }

    public int getMaxMp() {
        return maxMp;
    }

    public int getLevel() {
        return level;
    }

    public int getScore() {
        return score;
    }

    public void addScore(int points) {
        if (points > 0) {
            this.score += points;
        }
    }

    public void setDefending(boolean defending) {
        this.isDefending = defending;
    }

    public List<Item> getInventory() {
        return inventory;
    }

    public boolean canUseSpecialSkill() {
        return this.mp >= SKILL_MP_COST;
    }

    // --- Polymorphism: Override method dari GameCharacter ---
    @Override
    public String attack(GameCharacter target) {
        int variance = random.nextInt(5); // Variasi random 0 - 4
        boolean isCrit = random.nextDouble() < 0.20; // Peluang 20% Critical Hit
        int rawDamage = getAttackPower() + variance;

        if (isCrit) {
            rawDamage = (int) (rawDamage * 1.5);
        }

        int dealt = target.takeDamage(rawDamage);
        if (isCrit) {
            return String.format("[CRITICAL HIT!] %s menebas %s sebesar %d damage!",
                    getName(), target.getName(), dealt);
        }
        return String.format("%s menyerang %s sebesar %d damage.",
                getName(), target.getName(), dealt);
    }

    @Override
    public String useSpecialSkill(GameCharacter target) {
        if (!canUseSpecialSkill()) {
            return null;
        }

        setMp(this.mp - SKILL_MP_COST);
        int rawDamage = (int) (getAttackPower() * 1.8) + random.nextInt(6);
        int dealt = target.takeDamage(rawDamage);

        return String.format("%s mengaktifkan [Ember Slash]! %s menerima %d damage!",
                getName(), target.getName(), dealt);
    }

    @Override
    public int takeDamage(int rawDamage) {
        // Jika sedang Guard, damage mentah dipotong 50%
        int effectiveRaw = this.isDefending ? (rawDamage / 2) : rawDamage;
        this.isDefending = false;
        return super.takeDamage(effectiveRaw);
    }

    @Override
    public String getStatus() {
        return String.format("%s | MP: %d/%d | LV: %d | Score: %d",
                super.getStatus(), mp, maxMp, level, score);
    }

    // --- Fitur Inventory & Progresi Level ---
    public String useItem(int index) {
        if (index < 0 || index >= inventory.size()) {
            return null;
        }

        Item item = inventory.get(index);
        if (!item.isAvailable()) {
            return null;
        }

        item.consume();

        if (item.getType().equals("HEAL")) {
            int recovered = heal(item.getPower());
            return String.format("%s meminum %s dan memulihkan %d HP!",
                    getName(), item.getName(), recovered);
        } else if (item.getType().equals("BUFF")) {
            setAttackPower(getAttackPower() + item.getPower());
            return String.format("%s menggunakan %s! Attack Power meningkat +%d.",
                    getName(), item.getName(), item.getPower());
        }
        return null;
    }

    public void levelUp() {
        this.level++;
        setMaxHp(getMaxHp() + 20);
        setHp(getHp() + 40);
        setAttackPower(getAttackPower() + 4);
        setMp(this.maxMp);
        // Bonus 1 Crimson Potion tiap naik lantai
        this.inventory.get(0).addQuantity(1);
    }
}