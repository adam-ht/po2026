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
}
