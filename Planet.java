import java.util.ArrayList;
import java.util.Arrays;
import java.util.Random;

public class Planet {
    private final String name;
    private final int temperature;   // degrees C
    private final int difficulty;    // 1 (easy) - 5 (hard)
    private final int basePrice;
    private final int maxValue;      // 0 = no cap
    private final int habitability;  // 0-100
    private final int distance;      // fuel cost to reach
    private final ArrayList<String> resources;

    private boolean hasLife;
    private boolean owned;
    private int currentPrice;
    private int purchasePrice;
    private int invested;
    private int value;

    Planet(String name, int temperature, int difficulty, int basePrice, int maxValue,
           int habitability, int distance, String... resources) {
        this.name = name;
        this.temperature = temperature;
        this.difficulty = difficulty;
        this.basePrice = basePrice;
        this.maxValue = maxValue;
        this.habitability = habitability;
        this.distance = distance;
        this.resources = new ArrayList<>(Arrays.asList(resources));
        this.currentPrice = basePrice;
    }

    String getName() { return name; }
    int getDifficulty() { return difficulty; }
    int getDistance() { return distance; }
    int getCurrentPrice() { return currentPrice; }
    int getValue() { return value; }
    boolean isOwned() { return owned; }
    boolean hasLife() { return hasLife; }

    void rollLife(Random r) { hasLife = r.nextInt(100) < habitability + 30; }

    void rollPrice(Random r) {
        currentPrice = Math.max(1, (int) Math.round(basePrice * (0.7 + 0.6 * r.nextDouble())));
    }

    private int clamp(int v) {
        if (maxValue > 0) v = Math.min(v, maxValue);
        return Math.max(1, v);
    }

    void buy() {
        owned = true;
        purchasePrice = currentPrice;
        invested = 0;
        value = clamp(currentPrice);
    }

    int sell() {
        int got = value;
        owned = false;
        value = 0;
        invested = 0;
        purchasePrice = 0;
        return got;
    }

    String invest(int amount, Random r) {
        invested += amount;
        int before = value;
        // Small chance of total disaster, bigger on harder planets.
        if (r.nextInt(100) < 2 + difficulty) {
            value = 1;
            return "DISASTER! A catastrophe wiped out your holdings. " + name + " is now worth $1.";
        }
        double swing = 0.10 + 0.08 * difficulty;
        double mag = swing * (0.5 + r.nextDouble());
        boolean good = r.nextDouble() < 0.60;
        double factor = good ? 1 + mag : Math.max(0.0, 1 - mag * 1.2);
        value = clamp((int) Math.round((value + amount) * factor));
        String msg = good ? "Success! Your investment paid off." : "Ouch. The investment backfired.";
        msg += " Worth went from $" + before + " (+$" + amount + " invested) to $" + value + ".";
        if (maxValue > 0 && value == maxValue) msg += " (This planet has hit its max value of $" + maxValue + ".)";
        return msg;
    }

    // Monthly market movement for owned planets. Returns the change.
    int monthlyDrift(Random r) {
        int before = value;
        double pull = value < basePrice ? (basePrice - value) * 0.15 : 0; // low planets tend to recover
        double noise = value * (r.nextDouble() * 0.28 - 0.13);
        value = clamp((int) Math.round(value + pull + noise));
        return value - before;
    }

    String info() {
        StringBuilder sb = new StringBuilder();
        sb.append("\n--- ").append(name).append(" ---\n");
        sb.append("Temperature: ").append(temperature).append("C | Difficulty: ").append(difficulty)
                .append("/5 | Habitability: ").append(habitability).append("%\n");
        sb.append("Resources: ").append(String.join(", ", resources)).append("\n");
        sb.append(hasLife ? "Signs of LIFE detected - cargo may be found here.\n" : "No signs of life here.\n");
        if (maxValue > 0) sb.append("Max value cap: $").append(maxValue).append("\n");
        if (owned) {
            sb.append("YOU OWN THIS PLANET\n");
            sb.append("  Bought for: $").append(purchasePrice).append(" | Invested since: $").append(invested)
                    .append(" | Worth now: $").append(value).append("\n");
            int profit = value - purchasePrice - invested;
            sb.append("  Profit/Loss: ").append(profit >= 0 ? "+$" : "-$").append(Math.abs(profit)).append("\n");
        } else {
            sb.append("Asking price today: $").append(currentPrice).append(" (typical $").append(basePrice).append(")\n");
        }
        return sb.toString();
    }
}