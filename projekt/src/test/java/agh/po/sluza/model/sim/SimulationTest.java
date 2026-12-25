package agh.po.sluza.model.sim;

import agh.po.sluza.model.lock.*;
import agh.po.sluza.model.ship.Direction;
import agh.po.sluza.model.ship.Ship;
import agh.po.sluza.model.ship.ShipFactory;
import agh.po.sluza.model.ship.ShipType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SimulationTest {
    private Lock lock;
    private ShipFactory factory;
    private Simulation simulation;

    private Simulation copyBySerialization(Simulation original) throws Exception {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(original);
        }
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            return (Simulation) in.readObject();
        }
    }

    @BeforeEach
    void setUp() {
        Gate lowerGate = new Gate(GateSide.LOWER, 2);
        Gate upperGate = new Gate(GateSide.UPPER, 2);
        Chamber chamber = new Chamber(0.0, 4.0, 0.5, 8, 5);
        lock = new Lock(lowerGate, upperGate, chamber, 1);
        factory = new ShipFactory();
        simulation = new Simulation(lock, new AlternatingPolicy(), factory, tick -> List.of());
    }

    @Test
    void constructorRejectsNullArguments() {
        assertThrows(NullPointerException.class, () -> new Simulation(null, new AlternatingPolicy(), factory, tick -> List.of()));
        assertThrows(NullPointerException.class, () -> new Simulation(lock, null, factory, tick -> List.of()));
        assertThrows(NullPointerException.class, () -> new Simulation(lock, new AlternatingPolicy(), null, tick -> List.of()));
        assertThrows(NullPointerException.class, () -> new Simulation(lock, new AlternatingPolicy(), factory, null));
    }

    @Test
    void stepOnEmptySimulationOnlyAdvancesTime() {
        simulation.step();
        assertEquals(1, simulation.getTick());
        assertEquals(LockPhase.WAITING, lock.getPhase());
    }

    @Test
    void addShipRegistersShipInLock() {
        simulation.addShip(ShipType.PASSENGER_BOAT, Direction.UP);
        assertEquals(1, lock.getQueueSize(Direction.UP));
    }

    @Test
    void stepStartsCycleWhenShipIsWaiting() {
        simulation.addShip(ShipType.PASSENGER_BOAT, Direction.UP);

        simulation.step();

        assertEquals(LockPhase.OPENING_ENTRY_GATE, lock.getPhase());
    }

    @Test
    void stepRegistersShipsFromGenerator() {
        Ship boat = factory.create(ShipType.PASSENGER_BOAT, Direction.UP, 0);
        Simulation withGenerator = new Simulation(lock, new AlternatingPolicy(), factory, tick -> tick == 0 ? List.of(boat) : List.of());
        assertEquals(0, lock.getQueueSize(Direction.UP));

        withGenerator.step();

        assertEquals(1, lock.getQueueSize(Direction.UP));
    }

    @Test
    void singleBoatCrossesAndLockReturnsToWaiting() {
        Ship boat = factory.create(ShipType.PASSENGER_BOAT, Direction.UP, 0);
        Simulation withGenerator = new Simulation(lock, new AlternatingPolicy(), factory, tick -> tick == 0 ? List.of(boat) : List.of());
        assertEquals(0, lock.getQueueSize(Direction.UP));
        for(int i = 0; i<40; i++) {
            withGenerator.step();
        }
        assertEquals(0,lock.getQueueSize(Direction.UP));
        assertEquals(LockPhase.WAITING, lock.getPhase());
    }

    @Test
    void cyclesAlternateBetweenDirections() {
        Ship boat = factory.create(ShipType.PASSENGER_BOAT, Direction.UP, 0);
        Ship boat2 = factory.create(ShipType.PASSENGER_BOAT, Direction.DOWN, 0);
        Simulation withGenerator = new Simulation(lock, new AlternatingPolicy(), factory, tick -> tick == 0 ? List.of(boat, boat2) : List.of());
        assertEquals(0, lock.getQueueSize(Direction.UP));
        for(int i = 0; i<70; i++) {
            withGenerator.step();
        }
        assertTrue(boat2.getExitedTick() > boat.getExitedTick());
        assertEquals(LockPhase.WAITING, lock.getPhase());
    }

    @Test
    void snapshotOfNewSimulationIsEmpty() {
        SimulationSnapshot snapshot = simulation.getSnapshot();

        assertEquals(0, snapshot.tick());
        assertEquals(LockPhase.WAITING, snapshot.phase());
        assertEquals(0.0, snapshot.waterLevel(), 1e-9);
        assertEquals(GateState.CLOSED, snapshot.lowerGateState());
        assertEquals(GateState.CLOSED, snapshot.upperGateState());
        assertNull(snapshot.currentDirection());
        assertTrue(snapshot.upQueue().isEmpty());
        assertTrue(snapshot.downQueue().isEmpty());
        assertTrue(snapshot.chamberOccupants().isEmpty());
    }

    @Test
    void snapshotShowsWaitingShipInItsQueue() {
        simulation.addShip(ShipType.PASSENGER_BOAT, Direction.UP);

        SimulationSnapshot snapshot = simulation.getSnapshot();

        assertEquals(1, snapshot.upQueue().size());
        assertTrue(snapshot.upQueue().getFirst().contains("PASSENGER_BOAT"));
        assertTrue(snapshot.downQueue().isEmpty());
    }

    @Test
    void snapshotReflectsLockAfterFirstStep() {
        simulation.addShip(ShipType.PASSENGER_BOAT, Direction.UP);

        simulation.step();
        SimulationSnapshot snapshot = simulation.getSnapshot();

        assertEquals(1, snapshot.tick());
        assertEquals(LockPhase.OPENING_ENTRY_GATE, snapshot.phase());
        assertEquals(Direction.UP, snapshot.currentDirection());
        assertEquals(GateState.OPENING, snapshot.lowerGateState());
        assertEquals(GateState.CLOSED, snapshot.upperGateState());
    }

    @Test
    void snapshotShowsBoatInChamberAfterBoarding() {
        simulation.addShip(ShipType.PASSENGER_BOAT, Direction.UP);

        for (int i = 0; i < 5; i++) {
            simulation.step();
        }
        SimulationSnapshot snapshot = simulation.getSnapshot();

        assertEquals(LockPhase.BOARDING, snapshot.phase());
        assertTrue(snapshot.upQueue().isEmpty());
        assertEquals(1, snapshot.chamberOccupants().size());
    }

    @Test
    void simulationSurvivesSerialization() throws Exception {
        simulation.addShip(ShipType.PASSENGER_BOAT, Direction.UP);
        simulation.addShip(ShipType.BARGE, Direction.DOWN);
        for (int i = 0; i < 10; i++) simulation.step();

        Simulation loaded = copyBySerialization(simulation);

        assertEquals(simulation.getSnapshot(), loaded.getSnapshot());
    }

    @Test
    void loadedSimulationKeepsWorking() throws Exception {
        simulation.addShip(ShipType.PASSENGER_BOAT, Direction.UP);
        for (int i = 0; i < 10; i++) simulation.step();

        Simulation loaded = copyBySerialization(simulation);

        loaded.addShip(ShipType.CARGO_SHIP, Direction.DOWN);
        for (int i = 0; i < 100; i++) loaded.step();
        assertEquals(110, loaded.getTick());
    }
}
