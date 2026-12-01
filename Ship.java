import java.util.ArrayList;

public class Ship {
    private int fuel;
    private final int maxFuel;
    private final int capacity;
    private final ArrayList<Cargo> cargo = new ArrayList<>();

    Ship(int maxFuel, int capacity) {
        this.maxFuel = maxFuel;
        this.fuel = maxFuel;
        this.capacity = capacity;
    }

    int getFuel() { return fuel; }
    int getMaxFuel() { return maxFuel; }
    int getCapacity() { return capacity; }
    ArrayList<Cargo> getCargo() { return cargo; }

    int usedWeight() {
        int w = 0;
        for (Cargo c : cargo) w += c.getWeight();
        return w;
    }

    int cargoValue() {
        int v = 0;
        for (Cargo c : cargo) v += c.getValue();
        return v;
    }

    void addCargo(Cargo c) throws CargoFullException {
        if (usedWeight() + c.getWeight() > capacity) {
            throw new CargoFullException("Not enough room! (" + usedWeight() + "/" + capacity + " weight used)");
        }
        cargo.add(c);
    }

    Cargo removeCargo(int index) { return cargo.remove(index); }

    boolean useFuel(int amount) {
        if (amount > fuel) return false;
        fuel -= amount;
        return true;
    }

    void refuel(int amount) { fuel = Math.min(maxFuel, fuel + amount); }
}