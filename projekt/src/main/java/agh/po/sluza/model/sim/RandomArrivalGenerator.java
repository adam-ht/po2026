package agh.po.sluza.model.sim;

import agh.po.sluza.model.ship.Direction;
import agh.po.sluza.model.ship.Ship;
import agh.po.sluza.model.ship.ShipFactory;
import agh.po.sluza.model.ship.ShipType;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;

public class RandomArrivalGenerator implements ArrivalGenerator {
    private static final long serialVersionUID = 1L;
    private final ShipFactory factory;
    private final Random random; // To samo ziarno daje tę samą sekwencję przybyć
    private volatile double arrivalProbability; // Zmieniane z wątku interfejsu

    public RandomArrivalGenerator(ShipFactory factory, long seed, double arrivalProbability) {
        this.factory = Objects.requireNonNull(factory, "ShipFactory cannot be null");
        this.random = new Random(seed);
        setArrivalProbability(arrivalProbability);
    }

    public double getArrivalProbability() {
        return arrivalProbability;
    }

    public final void setArrivalProbability(double arrivalProbability) {
        if (!(arrivalProbability >= 0 && arrivalProbability <= 1)) {
            throw new IllegalArgumentException("Arrival probability must be between 0 and 1");
        }
        this.arrivalProbability = arrivalProbability;
    }

    @Override
    public List<Ship> generate(int tick) {
        List<Ship> newShips = new ArrayList<>();
        for (Direction direction : Direction.values()) {
            if (random.nextDouble() < arrivalProbability) {
                newShips.add(factory.create(pickRandomType(), direction, tick));
            }
        }
        return newShips;
    }

    private ShipType pickRandomType() {
        ShipType[] types = ShipType.values();
        return types[random.nextInt(types.length)];
    }
}
