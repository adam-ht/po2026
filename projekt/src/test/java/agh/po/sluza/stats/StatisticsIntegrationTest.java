package agh.po.sluza.stats;

import agh.po.sluza.model.lock.*;
import agh.po.sluza.model.ship.Direction;
import agh.po.sluza.model.ship.Ship;
import agh.po.sluza.model.ship.ShipFactory;
import agh.po.sluza.model.ship.ShipType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

public class StatisticsIntegrationTest {
    private Lock lock;
    private Gate upperGate;
    private Gate lowerGate;
    private Chamber chamber;
    private Statistics statistics;
    private ShipFactory factory;

    @BeforeEach
    void setUp() {
        lowerGate = new Gate(GateSide.LOWER, 2);
        upperGate = new Gate(GateSide.UPPER, 2);
        chamber = new Chamber(0.0, 4.0, 0.5, 8, 5);
        lock = new Lock(lowerGate, upperGate, chamber, 1);
        statistics = new Statistics();
        lock.addListener(statistics);
        factory = new ShipFactory();
    }

    @Test
    void countsEventsOfSingleCrossing() {
        Ship barge = factory.create(ShipType.BARGE, Direction.UP, 0);
        lock.registerArrival(barge);
        lock.startCycle(Direction.UP);
        int steps = 0;
        while (lock.getPhase() != LockPhase.WAITING) {
            lock.advance();
            if (++steps > 200) fail("Lock did not return to WAITING");
        }

        assertEquals(1, statistics.getArrivedCount());
        assertEquals(1, statistics.getBoardedCount());
        assertEquals(1, statistics.getCycleCount());
        assertEquals(1, statistics.getExitedCount());
    }
}
