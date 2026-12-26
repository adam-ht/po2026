package agh.po.sluza.model.lock;

import agh.po.sluza.model.ship.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class LockTest {
    private Gate lowerGate;
    private Gate upperGate;
    private Chamber chamber;
    private Lock lock;

    private static class RecordingListener implements LockListener {
        final List<String> events = new ArrayList<>();

        @Override public void onShipArrived(Ship ship, int tick) {
            events.add("arrived " + ship.getId() + " t" + tick);
        }
        @Override public void onShipBoarded(Ship ship, int tick) {
            events.add("boarded " + ship.getId() + " t" + tick);
        }
        @Override public void onShipExited(Ship ship, int tick) {
            events.add("exited " + ship.getId() + " t" + tick);
        }
        @Override public void onCycleStarted(Direction direction, int tick) {
            events.add("cycle started " + direction + " t" + tick);
        }
    }

    private void advanceUntil(LockPhase target) {
        for (int i = 0; i < 100; i++) {
            if (lock.getPhase() == target) {
                return;
            }
            lock.advance();
        }
        fail("Lock did not reach phase " + target + ", last phase "+ lock.getPhase() + ", tick" + lock.getTick());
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
    void constructorThrowsOnAgingStepLessThanZero() {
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
    void registerArrivalAcceptsOnShipExactlyWideAsChamber() {
        ShipFactory factory = new ShipFactory();
        Ship cargo = factory.create(ShipType.CARGO_SHIP, Direction.DOWN, 4);
        Gate lowerGate1 = new Gate(GateSide.LOWER, 2);
        Gate upperGate1 = new Gate(GateSide.UPPER, 2);
        Chamber narrowChamber = new Chamber(0.0, 4.0, 0.5, 8, 3);
        Lock narrowLock = new Lock(lowerGate1, upperGate1, narrowChamber, 1);
        narrowLock.registerArrival(cargo);
        assertEquals(1, narrowLock.getQueueSize(Direction.DOWN));
    }

    @Test
    void getTickIsIncrementing() {
        assertEquals(0, lock.getTick());
        lock.advance();
        assertEquals(LockPhase.WAITING, lock.getPhase());
        assertEquals(1, lock.getTick());
    }

    @Test
    void passengerBoatBoardsInOneTick() {
        ShipFactory factory = new ShipFactory();
        Ship passenger = factory.create(ShipType.PASSENGER_BOAT, Direction.UP, 0);
        lock.registerArrival(passenger);
        lock.startCycle(Direction.UP);
        advanceUntil(LockPhase.BOARDING);
        lock.advance();
        assertFalse(chamber.isEmpty());
        assertEquals(0, lock.getQueueSize(Direction.UP));
    }

    @Test
    void cargoShipBoardsInThreeTicks() {
        ShipFactory factory = new ShipFactory();
        Ship cargo = factory.create(ShipType.CARGO_SHIP, Direction.UP, 0);
        lock.registerArrival(cargo);
        lock.startCycle(Direction.UP);
        advanceUntil(LockPhase.BOARDING);
        lock.advance();
        lock.advance();
        assertTrue(chamber.isEmpty());
        lock.advance();
        assertFalse(chamber.isEmpty());
        assertEquals(0, lock.getQueueSize(Direction.UP));
    }

    @Test
    void shipFromOtherDirectionIsNotBoarding() {
        ShipFactory factory = new ShipFactory();
        Ship cargo = factory.create(ShipType.CARGO_SHIP, Direction.DOWN, 0);
        lock.registerArrival(cargo);
        lock.startCycle(Direction.UP);
        advanceUntil(LockPhase.BOARDING);
        lock.advance();
        lock.advance();
        assertTrue(chamber.isEmpty());
        lock.advance();
        assertTrue(chamber.isEmpty());
        assertEquals(1, lock.getQueueSize(Direction.DOWN));
    }

    @Test
    void shipsAreCorrectlyBoarded() {
        ShipFactory factory = new ShipFactory();
        Ship cargo = factory.create(ShipType.CARGO_SHIP, Direction.UP, 0);
        Ship barge = factory.create(ShipType.BARGE, Direction.UP, 0);
        Ship barge2 = factory.create(ShipType.BARGE, Direction.UP, 0);
        lock.registerArrival(cargo);
        lock.registerArrival(barge);
        lock.registerArrival(barge2);
        lock.startCycle(Direction.UP);
        advanceUntil(LockPhase.CLOSING_ENTRY_GATE);
        assertEquals(1, lock.getQueueSize(Direction.UP));
        assertEquals(7, chamber.getUsedCapacity());
    }

    @Test
    void gateClosesAfterAllShipsBoard() {
        ShipFactory factory = new ShipFactory();
        Ship cargo = factory.create(ShipType.CARGO_SHIP, Direction.UP, 0);
        Ship cargo2 = factory.create(ShipType.CARGO_SHIP, Direction.UP, 0);
        lock.registerArrival(cargo);
        lock.registerArrival(cargo2);
        lock.startCycle(Direction.UP);
        advanceUntil(LockPhase.BOARDING);
        for(int i=0; i < 6; i++){
            lock.advance();
        }
        assertEquals(LockPhase.BOARDING, lock.getPhase());
        assertEquals(6, chamber.getUsedCapacity());
        lock.advance();
        assertEquals(LockPhase.CLOSING_ENTRY_GATE, lock.getPhase());
        assertEquals(6, cargo.getWaitingTime());
    }

    @Test
    void allShipsAreMarkedExitedInBoardingOrder() {
        ShipFactory factory = new ShipFactory();
        Ship cargo = factory.create(ShipType.CARGO_SHIP, Direction.UP, 0);
        Ship passenger = factory.create(ShipType.PASSENGER_BOAT, Direction.UP, 0);
        lock.registerArrival(cargo);
        lock.registerArrival(passenger);
        lock.startCycle(Direction.UP);
        advanceUntil(LockPhase.CLOSING_EXIT_GATE);
        assertTrue(chamber.isEmpty());
        assertEquals(passenger.getExitedTick() + 1, cargo.getExitedTick());

    }

    @Test
    void exitGateClosesOnlyAfterLastShipLeaves() {
        ShipFactory factory = new ShipFactory();
        Ship cargo = factory.create(ShipType.CARGO_SHIP, Direction.UP, 0);
        Ship passenger = factory.create(ShipType.PASSENGER_BOAT, Direction.UP, 0);
        lock.registerArrival(cargo);
        lock.registerArrival(passenger);
        lock.startCycle(Direction.UP);
        advanceUntil(LockPhase.UNBOARDING);
        lock.advance(); // Passenger exits
        assertEquals(LockPhase.UNBOARDING, lock.getPhase());
        lock.advance(); // Cargo exits
        assertEquals(LockPhase.UNBOARDING, lock.getPhase());
        lock.advance();  // Closing exit gate
        assertEquals(LockPhase.CLOSING_EXIT_GATE, lock.getPhase());
    }

    @Test
    void unboardingWithEmptyChamberImmediatelyStartsClosingExitGate() {
        lock.startCycle(Direction.UP);
        advanceUntil(LockPhase.UNBOARDING);
        lock.advance(); // Closing gate
        assertEquals(LockPhase.CLOSING_EXIT_GATE, lock.getPhase());
    }

    @Test
    void getCurrentDirectionGivesNullOnNewLock() {
        assertNull(lock.getCurrentDirection());
    }

    @Test
    void getCurrentDirectionGivesUPAfterStartingCycle() {
        lock.startCycle(Direction.UP);
        assertEquals(Direction.UP, lock.getCurrentDirection());
    }

    @Test
    void getWaterLevelReturnsCurrentChamberLevel() {
        assertEquals(0.0, lock.getWaterLevel(), 1e-9);

        lock.startCycle(Direction.DOWN);
        lock.advance();
        lock.advance();
        lock.advance();

        assertEquals(1.5, lock.getWaterLevel(), 1e-9);
    }

    @Test
    void gateStateGettersReflectGates() {
        assertEquals(GateState.CLOSED, lock.getLowerGateState());
        assertEquals(GateState.CLOSED, lock.getUpperGateState());

        lock.startCycle(Direction.UP);
        lock.advance();

        assertEquals(GateState.OPENING, lock.getLowerGateState());
        assertEquals(GateState.CLOSED, lock.getUpperGateState());
    }

    @Test
    void queueDescriptionsListWaitingShips() {
        Ship boat = new ShipFactory().create(ShipType.PASSENGER_BOAT, Direction.UP, 0);
        lock.registerArrival(boat);

        assertEquals(List.of(boat.getDescription()), lock.getQueueDescriptions(Direction.UP));
        assertTrue(lock.getQueueDescriptions(Direction.DOWN).isEmpty());
    }

    @Test
    void queueDescriptionsAreACopy() {
        lock.registerArrival(new ShipFactory().create(ShipType.PASSENGER_BOAT, Direction.UP, 0));

        lock.getQueueDescriptions(Direction.UP).clear();

        assertEquals(1, lock.getQueueSize(Direction.UP));
    }

    @Test
    void chamberDescriptionsShowBoardedShip() {
        Ship boat = new ShipFactory().create(ShipType.PASSENGER_BOAT, Direction.UP, 0);
        lock.registerArrival(boat);
        assertTrue(lock.getChamberDescriptions().isEmpty());

        lock.startCycle(Direction.UP);
        advanceUntil(LockPhase.BOARDING);
        lock.advance();

        assertEquals(List.of(boat.getDescription()), lock.getChamberDescriptions());
    }

    @Test
    void currentDirectionIsRememberedAfterCycle() {
        assertNull(lock.getCurrentDirection());

        lock.startCycle(Direction.UP);
        assertEquals(Direction.UP, lock.getCurrentDirection());

        advanceUntil(LockPhase.WAITING);
        assertEquals(Direction.UP, lock.getCurrentDirection());
    }

    @Test
    void registerArrivalNotifiesListener() {
        RecordingListener listener = new RecordingListener();
        lock.addListener(listener);
        Ship boat = new ShipFactory().create(ShipType.PASSENGER_BOAT, Direction.UP, 0);

        lock.registerArrival(boat);

        assertEquals(List.of("arrived 1 t0"), listener.events);
    }

    @Test
    void registerArrivalDoesNotNotifyListenerWhenShipTooWide() {
        RecordingListener listener = new RecordingListener();
        Gate lowerGate1 = new Gate(GateSide.LOWER, 2);
        Gate upperGate1 = new Gate(GateSide.UPPER, 2);
        Chamber narrowChamber = new Chamber(0.0, 4.0, 0.5, 8, 2);
        Lock narrowLock = new Lock(lowerGate1, upperGate1, narrowChamber, 1);
        narrowLock.addListener(listener);
        Ship barge = new ShipFactory().create(ShipType.BARGE, Direction.UP, 0);

        assertThrows(IllegalArgumentException.class, ()-> narrowLock.registerArrival(barge));
        assertEquals(0, narrowLock.getQueueSize(Direction.UP));
        assertEquals(List.of(), listener.events);
    }

    @Test
    void listenerReceivesEventsOfSingleBoatInOrder() {
        RecordingListener listener = new RecordingListener();
        lock.addListener(listener);
        Ship boat = new ShipFactory().create(ShipType.PASSENGER_BOAT, Direction.UP, 0);

        lock.registerArrival(boat);
        lock.startCycle(Direction.UP);
        advanceUntil(LockPhase.WAITING);

        assertEquals(List.of("arrived 1 t0", "cycle started UP t0", "boarded 1 t4",
                "exited 1 t" + boat.getExitedTick()), listener.events);
    }

    @Test
    void allListenersReceiveEvent() {
        RecordingListener first = new RecordingListener();
        RecordingListener second = new RecordingListener();
        lock.addListener(first);
        lock.addListener(second);
        Ship boat = new ShipFactory().create(ShipType.PASSENGER_BOAT, Direction.UP, 0);

        lock.registerArrival(boat);

        assertEquals(List.of("arrived 1 t0"), first.events);
        assertEquals(List.of("arrived 1 t0"), second.events);
    }

    @Test
    void addListenerThrows() {
        assertThrows(NullPointerException.class, ()-> lock.addListener(null));
    }
}
