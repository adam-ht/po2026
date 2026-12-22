package agh.po.sluza.model.lock;

import agh.po.sluza.model.ship.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class LockTest {
    private Gate lowerGate;
    private Gate upperGate;
    private Chamber chamber;
    private Lock lock;

    private void advanceUntil(LockPhase target) {
        for (int i = 0; i < 100; i++) {
            if (lock.getPhase() == target) {
                return;
            }
            lock.advance();
        }
        fail("Lock did not reach phase " + target);
    }

    private int runFullCycleCheckingSafety(Direction direction) {
        lock.startCycle(direction);
        for (int tick = 0; tick < 200; tick++) {
            double levelBefore = chamber.getWaterLevel();
            lock.advance();
            assertSafe(levelBefore);
            if (lock.getPhase() == LockPhase.WAITING) {
                return tick + 1;
            }
        }
        fail("Cycle did not finish");
        return -1;
    }

    private void assertSafe(double levelBefore) {
        // R1: obie bramy nigdy jednocześnie niezamknięte
        assertFalse(!lowerGate.isClosed() && !upperGate.isClosed());
        // R2: brama niezamknięta tylko przy równym poziomie wody
        assertTrue(lowerGate.isClosed() || chamber.isLevelWith(GateSide.LOWER));
        assertTrue(upperGate.isClosed() || chamber.isLevelWith(GateSide.UPPER));
        // R3: woda zmienia poziom tylko przy obu bramach zamkniętych
        if (chamber.getWaterLevel() != levelBefore) {
            assertTrue(lowerGate.isClosed() && upperGate.isClosed());
        }
    }

    @BeforeEach
    void setUp() {
        lowerGate = new Gate(GateSide.LOWER, 2);
        upperGate = new Gate(GateSide.UPPER, 2);
        chamber = new Chamber(0.0, 4.0, 0.5, 8, 5);
        lock = new Lock(lowerGate, upperGate, chamber, 1);
    }

    @Test
    void constructorRejectsNullArguments() {
        assertThrows(NullPointerException.class, () -> new Lock(null, upperGate, chamber, 1));
        assertThrows(NullPointerException.class, () -> new Lock(lowerGate, null, chamber, 1));
        assertThrows(NullPointerException.class, () -> new Lock(lowerGate, upperGate, null, 1));
    }

    @Test
    void contructorThrowsOnAgingStepLessThanZero() {
        assertThrows(IllegalArgumentException.class, () -> new Lock(lowerGate, upperGate, chamber, 0));

    }

    @Test
    void fullCycleUpTakes24Ticks() {
        assertEquals(24, runFullCycleCheckingSafety(Direction.UP));
    }

    @Test
    void fullCycleDownFromEmptyChamberTakes32Ticks() {
        assertEquals(32, runFullCycleCheckingSafety(Direction.DOWN));
    }

    @Test
    void fullCycleDownRightAfterUpTakes24Ticks() {
        runFullCycleCheckingSafety(Direction.UP);
        assertEquals(24, runFullCycleCheckingSafety(Direction.DOWN));
    }

    @Test
    void constructorThrowsExceptionOnWrongSides(){
        assertThrows(IllegalArgumentException.class, () -> new Lock(upperGate, lowerGate, chamber, 1));
    }

    @Test
    void newLockIsWaiting() {
        assertEquals(LockPhase.WAITING, lock.getPhase());
        assertTrue(lowerGate.isClosed());
        assertTrue(upperGate.isClosed());
        assertTrue(chamber.isEmpty());
    }

    @Test
    void startCycleRejectsNullDirection() {
        assertThrows(NullPointerException.class, () -> lock.startCycle(null));
        assertEquals(LockPhase.WAITING, lock.getPhase());
    }

    @Test
    void startCycleBeginsLevelingToEntry() {
        lock.startCycle(Direction.UP);

        assertEquals(LockPhase.LEVELING_TO_ENTRY, lock.getPhase());
        assertTrue(lowerGate.isClosed());
        assertTrue(upperGate.isClosed());
    }

    @Test
    void cannotStartCycleWhileAnotherIsRunning() {
        lock.startCycle(Direction.UP);

        assertThrows(IllegalStateException.class, () -> lock.startCycle(Direction.DOWN));
    }

    @Test
    void alreadyLevelWaterStartsOpeningEntryGateImmediately() {
        lock.startCycle(Direction.UP);   // woda 0.0, brama wejściowa dolna: poziom się zgadza

        lock.advance();

        assertEquals(LockPhase.OPENING_ENTRY_GATE, lock.getPhase());
        assertEquals(GateState.OPENING, lowerGate.getState());
    }

    @Test
    void levelingToUpperEntryTakesOneTickPerStep() {
        lock.startCycle(Direction.DOWN); // woda 0.0, brama wejściowa górna na 4.0, krok 0.5 => 8 taktów

        for (int tick = 0; tick < 7; tick++) {
            lock.advance();
        }
        assertEquals(LockPhase.LEVELING_TO_ENTRY, lock.getPhase());
        assertEquals(3.5, chamber.getWaterLevel(), 1e-9);

        lock.advance();
        assertEquals(LockPhase.LEVELING_TO_ENTRY, lock.getPhase());
        lock.advance();
        assertEquals(LockPhase.OPENING_ENTRY_GATE, lock.getPhase());
        assertEquals(4.0, chamber.getWaterLevel(), 1e-9);
        assertEquals(GateState.OPENING, upperGate.getState());
    }

    @Test
    void boardingImmediatelyStartsClosingEntryGate() {
        lock.startCycle(Direction.UP);
        advanceUntil(LockPhase.BOARDING);

        lock.advance();

        assertEquals(LockPhase.CLOSING_ENTRY_GATE, lock.getPhase());
        assertEquals(GateState.CLOSING, lowerGate.getState());
    }

    @Test
    void entryGateClosesAndLevelingToExitStarts() {
        lock.startCycle(Direction.UP);
        advanceUntil(LockPhase.CLOSING_ENTRY_GATE);

        lock.advance();   // brama: został 1 takt
        assertEquals(LockPhase.CLOSING_ENTRY_GATE, lock.getPhase());

        lock.advance();   // brama CLOSED, faza jeszcze CLOSING_ENTRY_GATE
        assertTrue(lowerGate.isClosed());
        assertEquals(LockPhase.CLOSING_ENTRY_GATE, lock.getPhase());

        lock.advance();   // zmiana fazy
        assertEquals(LockPhase.LEVELING_TO_EXIT, lock.getPhase());
    }

    @Test
    void entryGateOpensAndBoardingStartsOneTickLater() {
        lock.startCycle(Direction.UP);
        lock.advance();                                   // startOpening
        lock.advance();                                   // brama: został 1 takt
        assertEquals(LockPhase.OPENING_ENTRY_GATE, lock.getPhase());

        lock.advance();                                   // brama OPEN, faza jeszcze stara
        assertTrue(lowerGate.isOpen());
        assertEquals(LockPhase.OPENING_ENTRY_GATE, lock.getPhase());

        lock.advance();                                   // zmiana fazy
        assertEquals(LockPhase.BOARDING, lock.getPhase());
    }

    @Test
    void advanceInWaitingDoesNothing() {
        lock.advance();
        assertEquals(LockPhase.WAITING, lock.getPhase());
    }

    @Test
    void fullCycleUpEndsWithWaterAtUpperLevelAndGatesClosed() {
        runFullCycleCheckingSafety(Direction.UP);

        assertEquals(4.0, chamber.getWaterLevel(), 1e-9);
        assertTrue(lowerGate.isClosed());
        assertTrue(upperGate.isClosed());
    }

    @Test
    void fullCycleDownEndsWithWaterAtLowerLevel() {
        runFullCycleCheckingSafety(Direction.DOWN);

        assertEquals(0.0, chamber.getWaterLevel(), 1e-9);
    }

    @Test
    void cyclesCanFollowEachOther() {
        runFullCycleCheckingSafety(Direction.UP);
        runFullCycleCheckingSafety(Direction.DOWN);
        runFullCycleCheckingSafety(Direction.UP);

        assertEquals(4.0, chamber.getWaterLevel(), 1e-9);
    }

    @Test
    void registerArrivalPutsShipInQueueOfItsDirection() {
        ShipFactory factory = new ShipFactory();
        Ship passenger = factory.create(ShipType.PASSENGER_BOAT, Direction.UP, 0);
        Ship barge = factory.create(ShipType.BARGE, Direction.DOWN, 0);
        Ship cargo = factory.create(ShipType.CARGO_SHIP, Direction.DOWN, 1);
        lock.registerArrival(barge);
        lock.registerArrival(passenger);
        lock.registerArrival(cargo);

        assertEquals(1, lock.getQueueSize(Direction.UP));
        assertEquals(2, lock.getQueueSize(Direction.DOWN));
    }

    @Test
    void registerArrivalThrowsOnNullShip() {
        assertThrows(NullPointerException.class, ()-> lock.registerArrival(null));
    }

    @Test
    void registerArrivalThrowsOnShipWiderThanChamber() {
        ShipFactory factory = new ShipFactory();
        Ship barge = factory.create(ShipType.BARGE, Direction.DOWN, 4);
        Gate lowerGate1 = new Gate(GateSide.LOWER, 2);
        Gate upperGate1 = new Gate(GateSide.UPPER, 2);
        Chamber narrowChamber = new Chamber(0.0, 4.0, 0.5, 8, 2);
        Lock narrowLock = new Lock(lowerGate1, upperGate1, narrowChamber, 1);
        assertThrows(IllegalArgumentException.class, ()-> narrowLock.registerArrival(barge));
        assertEquals(0, narrowLock.getQueueSize(Direction.DOWN));
    }

    @Test
    void registerArrivalAcceptsOnShipEqactlyWideAsChamber() {
        ShipFactory factory = new ShipFactory();
        Ship cargo = factory.create(ShipType.CARGO_SHIP, Direction.DOWN, 4);
        Gate lowerGate1 = new Gate(GateSide.LOWER, 2);
        Gate upperGate1 = new Gate(GateSide.UPPER, 2);
        Chamber narrowChamber = new Chamber(0.0, 4.0, 0.5, 8, 3);
        Lock narrowLock = new Lock(lowerGate1, upperGate1, narrowChamber, 1);
        narrowLock.registerArrival(cargo);
        assertEquals(1, narrowLock.getQueueSize(Direction.DOWN));
    }

}
