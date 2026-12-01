public class Artifact extends Cargo {
    private static final String[] NAMES = {"Ancient Alien Relic", "Fossilized Spore Pod", "Strange Glowing Orb", "Carved Obsidian Tablet"};

    Artifact(double condition) {
        super(NAMES[(int) (Math.random() * NAMES.length)], 700, 2, condition);
    }

    String getCategory() { return "Artifact"; }
}