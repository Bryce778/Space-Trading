public class FuelCell extends Cargo {
    FuelCell(double condition) { super("Fuel Cell", 150, 2, condition); }

    String getCategory() { return "Fuel"; }

    @Override
    boolean use(Ship ship) {
        ship.refuel(30);
        System.out.println("You slot in the fuel cell. Fuel is now " + ship.getFuel() + "/" + ship.getMaxFuel() + ".");
        return true;
    }
}