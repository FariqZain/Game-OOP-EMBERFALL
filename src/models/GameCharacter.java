package models;

/**
 * Abstract Class GameCharacter
 * Menerapkan konsep Abstraction dan Encapsulation (atribut private + getter/setter).
 */
public abstract class GameCharacter {
    private String name;
    private int hp;
    private int maxHp;
    private int attackPower;
    private int defense;

    public GameCharacter(String name, int maxHp, int attackPower, int defense) {
        this.name = name;
        this.maxHp = maxHp;
        this.hp = maxHp;
        this.attackPower = attackPower;
        this.defense = defense;
    }

    // --- Getter & Setter (Encapsulation) ---
    public String getName() {
        return name;
    }

    public int getHp() {
        return hp;
    }

    public void setHp(int hp) {
        // Validasi agar HP selalu berada di antara 0 dan maxHp
        if (hp < 0) {
            this.hp = 0;
        } else if (hp > this.maxHp) {
            this.hp = this.maxHp;
        } else {
            this.hp = hp;
        }
    }

    public int getMaxHp() {
        return maxHp;
    }

    public void setMaxHp(int maxHp) {
        if (maxHp > 0) {
            this.maxHp = maxHp;
        }
    }

    public int getAttackPower() {
        return attackPower;
    }

    public void setAttackPower(int attackPower) {
        if (attackPower > 0) {
            this.attackPower = attackPower;
        }
    }

    public int getDefense() {
        return defense;
    }

    public void setDefense(int defense) {
        if (defense >= 0) {
            this.defense = defense;
        }
    }

    // --- Method Umum ---
    public boolean isAlive() {
        return this.hp > 0;
    }

    public int takeDamage(int rawDamage) {
        // Damage minimal 1 agar pertarungan tidak buntu
        int actualDamage = Math.max(1, rawDamage - this.defense);
        setHp(this.hp - actualDamage);
        return actualDamage;
    }

    public int heal(int amount) {
        int hpBefore = this.hp;
        setHp(this.hp + amount);
        return this.hp - hpBefore;
    }

    public String getStatus() {
        return String.format("%s | HP: %d/%d | ATK: %d | DEF: %d",
                name, hp, maxHp, attackPower, defense);
    }

    // --- Abstract Methods (Polymorphism: wajib di-override subclass) ---
    public abstract String attack(GameCharacter target);

    public abstract String useSpecialSkill(GameCharacter target);
}
