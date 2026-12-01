public class Supplies extends Cargo {
    Supplies(double condition) { super("Supply Crate", 100, 4, condition); }

    String getCategory() { return "Supplies"; }
}