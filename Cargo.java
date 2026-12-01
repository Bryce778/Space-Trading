import java.util.Random;

abstract class Cargo {
    protected String name;
    protected int baseValue;
    protected int weight;
    protected double condition; // random quality multiplier

    Cargo(String name, int baseValue, int weight, double condition) {
        this.name = name;
        this.baseValue = baseValue;
        this.weight = weight;
        this.condition = condition;
    }

    int getValue() { return Math.max(1, (int) Math.round(baseValue * condition)); }
    int getBaseValue() { return baseValue; }
    int getWeight() { return weight; }
    String getName() { return name; }

    abstract String getCategory();

    // Some cargo can be used (e.g. fuel cells). Returns true if the item was consumed.
    boolean use(Ship ship) { return false; }

    String describe() {
        return String.format("%s [%s] weight %d, worth $%d", name, getCategory(), weight, getValue());
    }

    // Better planets (higher difficulty) give better loot.
    static Cargo randomLoot(int difficulty, Random r) {
        int roll = r.nextInt(100) + difficulty * 5;
        double cond = 0.7 + r.nextDouble() * 0.6 + difficulty * 0.05;
        if (roll >= 100) return new Artifact(cond);
        if (roll >= 75) return new Mineral(cond);
        if (roll >= 50) return new FuelCell(cond);
        return new Supplies(cond);
    }
}