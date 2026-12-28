package agh.po.sluza.stats;

import agh.po.sluza.model.ship.Direction;
import agh.po.sluza.model.ship.Ship;
import agh.po.sluza.model.ship.ShipFactory;
import agh.po.sluza.model.ship.ShipType;
import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

public class StatisticsTest {
    private Statistics statistics;
    private Ship boat;

    @BeforeEach
    void setUp() {
        statistics = new Statistics();
        boat = new ShipFactory().create(ShipType.PASSENGER_BOAT, Direction.UP, 0);
    }

    @Test
    void rejectsNullArguments() {
        assertThrows(NullPointerException.class, () -> statistics.onShipArrived(null, 0));
        assertThrows(NullPointerException.class, () -> statistics.onShipBoarded(null, 0));
        assertThrows(NullPointerException.class, () -> statistics.onShipExited(null, 0));
        assertThrows(NullPointerException.class, () -> statistics.onCycleStarted(null, 0));
    }

    @Test
    void countsArrivedShips() {
        statistics.onShipArrived(boat, 0);
        statistics.onShipArrived(boat, 1);

        assertEquals(2, statistics.getArrivedCount());
        assertEquals(0, statistics.getBoardedCount());
        assertEquals(0, statistics.getExitedCount());
        assertEquals(0, statistics.getCycleCount());
    }

    @Test
    void countsBoardedShips() {
        statistics.onShipBoarded(boat, 0);
        statistics.onShipBoarded(boat, 1);

        assertEquals(2, statistics.getBoardedCount());
        assertEquals(0, statistics.getArrivedCount());
        assertEquals(0, statistics.getExitedCount());
        assertEquals(0, statistics.getCycleCount());
    }

    @Test
    void countsExitedShips() {
        statistics.onShipExited(boat, 0);
        statistics.onShipExited(boat, 1);

        assertEquals(2, statistics.getExitedCount());
        assertEquals(0, statistics.getArrivedCount());
        assertEquals(0, statistics.getBoardedCount());
        assertEquals(0, statistics.getCycleCount());
    }

    @Test
    void countsCycles() {
        statistics.onCycleStarted(Direction.UP, 0);
        statistics.onCycleStarted(Direction.DOWN, 1);

        assertEquals(2, statistics.getCycleCount());
        assertEquals(0, statistics.getArrivedCount());
        assertEquals(0, statistics.getBoardedCount());
        assertEquals(0, statistics.getExitedCount());
    }

    @Test
    void startsWithZero() {
        assertEquals(0, statistics.getArrivedCount());
        assertEquals(0, statistics.getBoardedCount());
        assertEquals(0, statistics.getExitedCount());
        assertEquals(0, statistics.getCycleCount());
    }

    @Test
    void averageWaitTimeOfOneShip() {
        Ship ship = new ShipFactory().create(ShipType.PASSENGER_BOAT, Direction.UP, 2);

        statistics.onShipBoarded(ship, 7);

        assertEquals(5.0, statistics.getAverageWaitTime(), 1e-9);
    }

    @Test
    void averageWaitTimeOfTwoShips() {
        Ship first = new ShipFactory().create(ShipType.PASSENGER_BOAT, Direction.UP, 2);
        Ship second = new ShipFactory().create(ShipType.PASSENGER_BOAT, Direction.UP, 4);

        statistics.onShipBoarded(first, 7);   // czekał 5
        statistics.onShipBoarded(second, 7);  // czekał 3

        assertEquals(4.0, statistics.getAverageWaitTime(), 1e-9);
    }

    @Test
    void averageWaitTimeIsZeroWhenNobodyBoarded() {
        assertEquals(0.0, statistics.getAverageWaitTime(), 1e-9);
    }

    @Test
    void averageWaitTimeIsNotRoundedDown() {
        Ship first = new ShipFactory().create(ShipType.PASSENGER_BOAT, Direction.UP, 2);
        Ship second = new ShipFactory().create(ShipType.PASSENGER_BOAT, Direction.UP, 5);

        statistics.onShipBoarded(first, 7);   // czekał 5
        statistics.onShipBoarded(second, 7);  // czekał 2

        assertEquals(3.5, statistics.getAverageWaitTime(), 1e-9);
    }

    @Test
    void maxWaitTimeIsZeroWhenNobodyBoarded() {
        assertEquals(0, statistics.getMaxWaitTime());
    }

    @Test
    void maxWaitTimeOfLongerWaitFirst() {
        Ship slow = new ShipFactory().create(ShipType.PASSENGER_BOAT, Direction.UP, 2);
        Ship fast = new ShipFactory().create(ShipType.PASSENGER_BOAT, Direction.UP, 5);

        statistics.onShipBoarded(slow, 7);   // czekał 5
        statistics.onShipBoarded(fast, 7);   // czekał 2

        assertEquals(5, statistics.getMaxWaitTime());
    }

    @Test
    void maxWaitTimeOfLongerWaitLast() {
        Ship fast = new ShipFactory().create(ShipType.PASSENGER_BOAT, Direction.UP, 5);
        Ship slow = new ShipFactory().create(ShipType.PASSENGER_BOAT, Direction.UP, 2);

        statistics.onShipBoarded(fast, 7);   // czekał 2
        statistics.onShipBoarded(slow, 7);   // czekał 5

        assertEquals(5, statistics.getMaxWaitTime());
    }
}
