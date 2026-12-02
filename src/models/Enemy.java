package models;

import java.util.Random;

/**
 * Class Enemy (Subclass dari GameCharacter)
 * Mengimplementasikan perilaku serangan musuh secara polymorphic dengan AI sederhana.
 */
public class Enemy extends GameCharacter {
    private String type;        // "Guardian" atau "Boss"
    private int rewardScore;
    private String skillName;
    private Random random;

    public Enemy(String name, int maxHp, int attackPower, int defense,
                 String type, int rewardScore, String skillName) {
        super(name, maxHp, attackPower, defense);
        this.type = type;
        this.rewardScore = rewardScore;
        this.skillName = skillName;
        this.random = new Random();
    }

    public String getType() {
        return type;
    }

    public int getRewardScore() {
        return rewardScore;
    }

    public String getSkillName() {
        return skillName;
    }

    // --- Polymorphism: Implementasi attack & special skill versi Enemy ---
    @Override
    public String attack(GameCharacter target) {
        int rawDamage = getAttackPower() + random.nextInt(4); // Variasi 0 - 3
        int dealt = target.takeDamage(rawDamage);
        return String.format("%s menyerang %s sebesar %d damage.",
                getName(), target.getName(), dealt);
    }

    @Override
    public String useSpecialSkill(GameCharacter target) {
        int rawDamage = (int) (getAttackPower() * 1.5);
        int dealt = target.takeDamage(rawDamage);
        return String.format("%s melancarkan [%s]! %s menerima %d damage!",
                getName(), skillName, target.getName(), dealt);
    }

    // AI sederhana untuk memilih aksi musuh di setiap giliran
    public String chooseAction(GameCharacter target) {
        boolean isEnragedBoss = type.equals("Boss") && getHp() <= (getMaxHp() / 2);
        double skillChance = isEnragedBoss ? 0.45 : 0.25;

        if (random.nextDouble() < skillChance) {
            return useSpecialSkill(target);
        }
        return attack(target);
    }

    @Override
    public String getStatus() {
        return String.format("[%s] %s", type, super.getStatus());
    }
}