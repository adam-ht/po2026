package agh.po.sluza.model.sim;

import agh.po.sluza.model.ship.Direction;
import agh.po.sluza.model.ship.Ship;
import agh.po.sluza.model.ship.ShipFactory;
import agh.po.sluza.model.ship.ShipType;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class RandomArrivalGeneratorTest {
    private static final long SEED = 42;

    private List<String> generateDescriptions(long seed) {
        ArrivalGenerator generator = new RandomArrivalGenerator(new ShipFactory(), seed, 0.3);
        List<String> descriptions = new ArrayList<>();
        for (int tick = 0; tick < 100; tick++) {
            for (Ship ship : generator.generate(tick)) {
                descriptions.add(tick + ": " + ship.getDescription());
            }
        }
        return descriptions;
    }

    @Test
    void sameSeedGivesSameArrivals() {
        assertFalse(generateDescriptions(SEED).isEmpty());
        assertEquals(generateDescriptions(SEED), generateDescriptions(SEED));
    }

    @Test
    void differentSeedsGiveDifferentArrivals() {
        assertNotEquals(generateDescriptions(SEED), generateDescriptions(SEED + 1));
    }

    @Test
    void zeroProbabilityGeneratesNoShips() {
        ArrivalGenerator generator = new RandomArrivalGenerator(new ShipFactory(), SEED, 0);
        for (int tick = 0; tick < 100; tick++) {
            assertTrue(generator.generate(tick).isEmpty());
        }
    }

    @Test
    void fullProbabilityGeneratesOneShipPerDirectionWithCurrentTick() {
        ArrivalGenerator generator = new RandomArrivalGenerator(new ShipFactory(), SEED, 1);
        for (int tick = 0; tick < 100; tick++) {
            List<Ship> ships = generator.generate(tick);
            assertEquals(2, ships.size());
            Ship first = ships.get(0);
            Ship second = ships.get(1);
            assertEquals(Direction.UP, first.getDirection());
            assertEquals(Direction.DOWN, second.getDirection());
            assertEquals(tick, first.getArrivalTick());
            assertEquals(tick, second.getArrivalTick());
        }
    }

    @Test
    void allShipTypesAreGenerated() {
        ArrivalGenerator generator = new RandomArrivalGenerator(new ShipFactory(), SEED, 1);
        Set<ShipType> types = EnumSet.noneOf(ShipType.class);
        for (int tick = 0; tick < 100; tick++) {
            for (Ship ship : generator.generate(tick)) {
                types.add(ship.getType());
            }
        }
        assertEquals(EnumSet.allOf(ShipType.class), types);
    }

    @Test
    void constructorRejectsProbabilityOutsideRange() {
        ShipFactory factory = new ShipFactory();
        assertThrows(IllegalArgumentException.class, () -> new RandomArrivalGenerator(factory, SEED, -0.1));
        assertThrows(IllegalArgumentException.class, () -> new RandomArrivalGenerator(factory, SEED, 1.1));
        assertThrows(IllegalArgumentException.class, () -> new RandomArrivalGenerator(factory, SEED, Double.NaN));
    }

    @Test
    void probabilityCanBeChangedDuringSimulation() {
        RandomArrivalGenerator generator = new RandomArrivalGenerator(new ShipFactory(), SEED, 0);
        generator.setArrivalProbability(1);
        assertEquals(2, generator.generate(0).size());
        assertThrows(IllegalArgumentException.class, () -> generator.setArrivalProbability(2));
        assertEquals(1, generator.getArrivalProbability());
    }

    @Test
    void constructorRejectsNullFactory() {
        assertThrows(NullPointerException.class, () -> new RandomArrivalGenerator(null, SEED, 0.3));
    }
}
