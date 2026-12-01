import java.util.*;

/* ===================== Game ===================== */

public class SpaceTrader {
    static final int MONTHS = 12;
    static final int SHIP_RENT = 300;
    static final int LICENSE_FEE = 200;
    static final int START_MONEY = 6000;
    static final int EARTH_FUEL_COST = 5;
    static final int FUEL_PRICE = 3;

    private final Scanner in = new Scanner(System.in);
    private final Random rnd = new Random();
    private final Balance balance = new Balance(START_MONEY);
    private final Ship ship = new Ship(120, 20);
    private final ArrayList<Planet> planets = new ArrayList<>();
    private boolean gameOver = false;
    private int tripsLeft;
    private boolean rechooseLeft;

    public static void main(String[] args) {
        new SpaceTrader().play();
    }

    SpaceTrader() {
        planets.add(new Planet("Moon", -20, 1, 900, 1800, 25, 5, "Helium-3", "Regolith"));
        planets.add(new Planet("Mercury", 167, 2, 1200, 0, 5, 15, "Iron", "Sulfur"));
        planets.add(new Planet("Mars", -63, 2, 1500, 3500, 40, 12, "Iron Oxide", "Subsurface Ice"));
        planets.add(new Planet("Venus", 465, 4, 2800, 0, 5, 12, "Sulfur", "Rare Gases"));
        planets.add(new Planet("Pluto", -225, 3, 2000, 4500, 5, 42, "Nitrogen Ice", "Methane"));
        planets.add(new Planet("Uranus", -195, 4, 4000, 0, 5, 34, "Ammonia Ice", "Diamonds"));
        planets.add(new Planet("Neptune", -200, 4, 4500, 9000, 5, 38, "Methane", "Diamonds"));
        planets.add(new Planet("Saturn", -140, 5, 6000, 12000, 10, 28, "Hydrogen", "Ring Ice"));
        planets.add(new Planet("Jupiter", -110, 5, 6500, 0, 10, 22, "Hydrogen", "Metallic Hydrogen"));
        for (Planet p : planets) p.rollLife(rnd); // the randomizer decides which planets have life
    }

    /* ---------- exception handling ---------- */

    private int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String line = in.nextLine().trim();
            try {
                int v = Integer.parseInt(line);
                if (v < min || v > max) {
                    throw new IllegalArgumentException("Please choose a number between " + min + " and " + max + ".");
                }
                return v;
            } catch (NumberFormatException e) {
                System.out.println("That's not a valid number.");
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    /* ---------- main flow ---------- */

    void play() {
        System.out.println("=====================================");
        System.out.println("        SOLAR SYSTEM TRADER");
        System.out.println("=====================================");
        System.out.println("You're a new astronaut on Earth with a ship and a planet-trading license.");
        System.out.println("Buy planets when they're cheap, invest wisely, and sell high.");
        System.out.println("Every month you owe $" + SHIP_RENT + " ship rent + $" + LICENSE_FEE + " license fee.");
        System.out.println("Miss a payment (and have nothing to sell) and the game is over.");
        System.out.println("You have " + MONTHS + " months. Good luck!\n");

        for (int round = 1; round <= MONTHS && !gameOver; round++) {
            playRound(round);
            endOfMonth(round);
        }
        finalTally();
    }

    private void playRound(int round) {
        tripsLeft = 2 + rnd.nextInt(2); // 2 or 3 trips
        rechooseLeft = true;
        for (Planet p : planets) p.rollPrice(rnd);

        ArrayList<Planet> shuffled = new ArrayList<>(planets);
        Collections.shuffle(shuffled, rnd);
        List<Planet> offers = shuffled.subList(0, 5);

        while (tripsLeft > 0) {
            System.out.println("\n===== MONTH " + round + "/" + MONTHS + " =====");
            System.out.println("Balance: $" + balance.get() + " | Fuel: " + ship.getFuel() + "/" + ship.getMaxFuel()
                    + " | Cargo: " + ship.usedWeight() + "/" + ship.getCapacity()
                    + " | Trips left: " + tripsLeft + " | Free rechoose: " + (rechooseLeft ? "yes" : "no"));
            System.out.println("Fees due at month end: $" + (SHIP_RENT + LICENSE_FEE));
            System.out.println("Where to?");
            for (int i = 0; i < offers.size(); i++) {
                Planet p = offers.get(i);
                String status = p.isOwned() ? "OWNED, worth $" + p.getValue() : "price $" + p.getCurrentPrice();
                System.out.printf("  %d) %-8s diff %d/5, fuel %d, %s%n", i + 1, p.getName(),
                        p.getDifficulty(), p.getDistance(), status);
            }
            System.out.println("  6) Earth (store & refuel, fuel " + EARTH_FUEL_COST + ")");
            System.out.println("  7) Manage cargo (free)");
            System.out.println("  8) End the month now");

            int c = readInt("> ", 1, 8);
            if (c <= 5) visitPlanet(offers.get(c - 1));
            else if (c == 6) visitEarth();
            else if (c == 7) manageCargo();
            else { tripsLeft = 0; }
        }
        System.out.println("\nNo trips left this month. Press Enter to end the month...");
        in.nextLine();
    }

    /* ---------- planets ---------- */

    private void visitPlanet(Planet p) {
        if (!ship.useFuel(p.getDistance())) {
            System.out.println("Not enough fuel to reach " + p.getName() + " (needs " + p.getDistance() + "). Pick another destination.");
            return;
        }
        System.out.println("\n>>> You land on " + p.getName() + " (fuel left: " + ship.getFuel() + ")");
        boolean done = false;
        while (!done) {
            System.out.println(p.info());
            ArrayList<String> options = new ArrayList<>();
            if (p.isOwned()) {
                options.add("Invest in planet");
                options.add("Sell planet");
            } else {
                options.add("Buy planet");
            }
            if (p.hasLife()) options.add("Search for cargo");
            options.add("Leave planet");
            for (int i = 0; i < options.size(); i++) System.out.println("  " + (i + 1) + ") " + options.get(i));

            String choice = options.get(readInt("> ", 1, options.size()) - 1);
            switch (choice) {
                case "Buy planet": done = buyPlanet(p); break;
                case "Invest in planet": done = investInPlanet(p); break;
                case "Sell planet": done = sellPlanet(p); break;
                case "Search for cargo": done = searchForCargo(p); break;
                default: // Leave
                    if (rechooseLeft) {
                        rechooseLeft = false;
                        System.out.println("You lift off. You may choose a different destination (free rechoose used).");
                    } else {
                        tripsLeft--;
                        System.out.println("You lift off. That used up a trip.");
                    }
                    return;
            }
        }
        tripsLeft--;
    }

    private boolean buyPlanet(Planet p) {
        try {
            balance.withdraw(p.getCurrentPrice());
            p.buy();
            System.out.println("You bought " + p.getName() + " for $" + p.getCurrentPrice() + "!");
            return true;
        } catch (InsufficientFundsException e) {
            System.out.println(e.getMessage());
            return false;
        }
    }

    private boolean investInPlanet(Planet p) {
        System.out.print("Amount to invest (0 to cancel): $");
        try {
            int amount = Integer.parseInt(in.nextLine().trim());
            if (amount == 0) return false;
            balance.withdraw(amount); // throws on negative or too-large amounts
            System.out.println(p.invest(amount, rnd));
            return true;
        } catch (NumberFormatException e) {
            System.out.println("Please enter a whole number.");
        } catch (IllegalArgumentException | InsufficientFundsException e) {
            System.out.println(e.getMessage());
        }
        return false;
    }

    private boolean sellPlanet(Planet p) {
        int got = p.sell();
        balance.deposit(got);
        System.out.println("You sold " + p.getName() + " for $" + got + ".");
        return true;
    }

    private boolean searchForCargo(Planet p) {
        System.out.println("You send out a survey team...");
        int chance = 35 + p.getDifficulty() * 8;
        if (rnd.nextInt(100) < chance) {
            Cargo loot = Cargo.randomLoot(p.getDifficulty(), rnd);
            System.out.println("Found: " + loot.describe());
            try {
                ship.addCargo(loot);
                System.out.println("Loaded onto your ship.");
            } catch (CargoFullException e) {
                System.out.println(e.getMessage() + " You had to leave it behind.");
            }
        } else {
            System.out.println("The team comes back empty-handed.");
        }
        return true;
    }

    /* ---------- Earth store ---------- */

    private Cargo makeCargo(int index) {
        double cond = 0.7 + rnd.nextDouble() * 0.6;
        switch (index) {
            case 0: return new FuelCell(cond);
            case 1: return new Supplies(cond);
            case 2: return new Mineral(cond);
            default: return new Artifact(cond);
        }
    }

    private void visitEarth() {
        if (!ship.useFuel(EARTH_FUEL_COST)) {
            System.out.println("Not enough fuel to return to Earth.");
            return;
        }
        System.out.println("\n>>> Welcome back to Earth! (fuel left: " + ship.getFuel() + ")");
        Cargo[] catalog = {new FuelCell(1), new Supplies(1), new Mineral(1), new Artifact(1)};
        boolean shopping = true;
        while (shopping) {
            System.out.println("\n--- Earth Store --- Balance: $" + balance.get()
                    + " | Cargo: " + ship.usedWeight() + "/" + ship.getCapacity());
            System.out.println("(Item quality is random - it may be worth more or less than the price.)");
            for (int i = 0; i < catalog.length; i++) {
                System.out.printf("  %d) %-18s $%d (weight %d)%n", i + 1, catalog[i].getName(),
                        catalog[i].getBaseValue(), catalog[i].getWeight());
            }
            System.out.println("  5) Refuel ($" + FUEL_PRICE + "/unit)");
            System.out.println("  6) Sell / use cargo");
            System.out.println("  7) Leave Earth");
            int c = readInt("> ", 1, 7);
            if (c <= 4) {
                Cargo item = makeCargo(c - 1);
                int price = item.getBaseValue();
                try {
                    balance.withdraw(price);
                    try {
                        ship.addCargo(item);
                        System.out.println("Bought: " + item.describe());
                    } catch (CargoFullException e) {
                        balance.deposit(price); // refund
                        System.out.println(e.getMessage() + " Purchase cancelled.");
                    }
                } catch (InsufficientFundsException e) {
                    System.out.println(e.getMessage());
                }
            } else if (c == 5) {
                int need = ship.getMaxFuel() - ship.getFuel();
                if (need == 0) {
                    System.out.println("Your tank is already full.");
                } else {
                    int units = readInt("Units to buy (0-" + need + "): ", 0, need);
                    if (units > 0) {
                        try {
                            balance.withdraw(units * FUEL_PRICE);
                            ship.refuel(units);
                            System.out.println("Fuel is now " + ship.getFuel() + "/" + ship.getMaxFuel() + ".");
                        } catch (InsufficientFundsException e) {
                            System.out.println(e.getMessage());
                        }
                    }
                }
            } else if (c == 6) {
                manageCargo();
            } else {
                shopping = false;
            }
        }
        tripsLeft--;
    }

    /* ---------- cargo management ---------- */

    private void manageCargo() {
        while (true) {
            ArrayList<Cargo> cargo = ship.getCargo();
            if (cargo.isEmpty()) {
                System.out.println("Your cargo hold is empty.");
                return;
            }
            System.out.println("\nCargo hold (" + ship.usedWeight() + "/" + ship.getCapacity() + "):");
            for (int i = 0; i < cargo.size(); i++) System.out.println("  " + (i + 1) + ") " + cargo.get(i).describe());
            int pick = readInt("Select an item (0 = back): ", 0, cargo.size());
            if (pick == 0) return;
            Cargo item = cargo.get(pick - 1);
            int action = readInt("1) Sell for $" + item.getValue() + "  2) Use  3) Cancel: ", 1, 3);
            if (action == 1) {
                balance.deposit(item.getValue());
                ship.removeCargo(pick - 1);
                System.out.println("Sold " + item.getName() + " for $" + item.getValue() + ".");
            } else if (action == 2) {
                if (item.use(ship)) ship.removeCargo(pick - 1);
                else System.out.println("You can't use that - try selling it.");
            }
        }
    }

    /* ---------- end of month ---------- */

    private void endOfMonth(int round) {
        int due = SHIP_RENT + LICENSE_FEE;
        System.out.println("\n===== END OF MONTH " + round + " =====");

        for (Planet p : planets) {
            if (p.isOwned()) {
                int change = p.monthlyDrift(rnd);
                System.out.println(p.getName() + " market moved " + (change >= 0 ? "+$" : "-$") + Math.abs(change)
                        + " (now worth $" + p.getValue() + ")");
            }
        }

        System.out.println("Fees due: $" + due + " (rent $" + SHIP_RENT + " + license $" + LICENSE_FEE + ")");
        while (balance.get() < due) {
            ArrayList<Planet> owned = new ArrayList<>();
            for (Planet p : planets) if (p.isOwned()) owned.add(p);
            int n = ship.getCargo().size();
            if (n == 0 && owned.isEmpty()) {
                System.out.println("You can't pay your fees and have nothing left to sell. The bank repossesses your ship!");
                gameOver = true;
                return;
            }
            System.out.println("You're $" + (due - balance.get()) + " short. You must sell something:");
            int idx = 1;
            for (Cargo c : ship.getCargo()) System.out.println("  " + (idx++) + ") " + c.describe());
            for (Planet p : owned) {
                System.out.println("  " + (idx++) + ") Planet " + p.getName() + " (fire sale: $" + (int) (p.getValue() * 0.9) + ")");
            }
            int pick = readInt("> ", 1, idx - 1);
            if (pick <= n) {
                balance.deposit(ship.removeCargo(pick - 1).getValue());
            } else {
                balance.deposit((int) (owned.get(pick - n - 1).sell() * 0.9));
            }
        }
        try {
            balance.withdraw(due);
            System.out.println("Fees paid. Balance: $" + balance.get());
        } catch (InsufficientFundsException e) {
            gameOver = true; // should not happen, loop above guarantees funds
        }
    }

    /* ---------- final results ---------- */

    private void finalTally() {
        System.out.println("\n=====================================");
        System.out.println(gameOver ? "   GAME OVER - GROUNDED ON EARTH" : "   YEAR COMPLETE - RETURNING TO EARTH");
        System.out.println("=====================================");
        int planetWorth = 0;
        for (Planet p : planets) if (p.isOwned()) planetWorth += p.getValue();
        int cargoWorth = ship.cargoValue();
        int total = balance.get() + cargoWorth + planetWorth;

        System.out.println("Balance:        $" + balance.get());
        System.out.println("Cargo worth:    $" + cargoWorth);
        System.out.println("Planets worth:  $" + planetWorth);
        System.out.println("TOTAL:          $" + total);

        String rank;
        if (gameOver) rank = "Bankrupt Astronaut";
        else if (total < 1000) rank = "Space Debris";
        else if (total < 5000) rank = "Rookie Pilot";
        else if (total < 10000) rank = "Orbital Trader";
        else if (total < 20000) rank = "Interplanetary Mogul";
        else rank = "Solar System Tycoon";
        System.out.println("\nYour rank: " + rank);
    }
}