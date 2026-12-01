public class Mineral extends Cargo {
    private static final String[] NAMES = {"Helium-3 Canister", "Iron Ore Chunk", "Platinum Nodules", "Crystal Geode", "Lithium Vein Sample"};

    Mineral(double condition) {
        super(NAMES[(int) (Math.random() * NAMES.length)], 300, 3, condition);
    }

    String getCategory() { return "Mineral"; }
}