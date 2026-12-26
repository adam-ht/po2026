package agh.po.sluza.model.sim;

import agh.po.sluza.model.lock.GateState;
import agh.po.sluza.model.lock.LockPhase;
import agh.po.sluza.model.ship.Direction;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SimulationSnapshotTest {
    private SimulationSnapshot snapshotWith(List<String> up, List<String> down, List<String> chamber) {
        return new SimulationSnapshot(5, LockPhase.BOARDING, 2.5,
                GateState.CLOSED, GateState.OPEN, Direction.UP, up, down, chamber);
    }

    @Test
    void storesAllValues() {
        List<String> up = List.of("#1 PASSENGER_BOAT (UP)");
        List<String> down = List.of("#2 BARGE (DOWN)");
        List<String> chamber = List.of("#3 CARGO_SHIP (UP)");
        SimulationSnapshot snapshot = snapshotWith(up, down, chamber);

        assertEquals(5, snapshot.tick());
        assertEquals(LockPhase.BOARDING, snapshot.phase());
        assertEquals(2.5, snapshot.waterLevel(), 1e-9);
        assertEquals(GateState.CLOSED, snapshot.lowerGateState());
        assertEquals(GateState.OPEN, snapshot.upperGateState());
        assertEquals(Direction.UP, snapshot.currentDirection());
        assertEquals(up, snapshot.upQueue());
        assertEquals(down, snapshot.downQueue());
        assertEquals(chamber, snapshot.chamberOccupants());
    }

    @Test
    void listsAreCopiedOnCreation() {
        List<String> up = new ArrayList<>();
        up.add("A");

        SimulationSnapshot snapshot = snapshotWith(up, List.of(), List.of());
        up.add("B");

        assertEquals(List.of("A"), snapshot.upQueue());
    }

    @Test
    void currentDirectionCanBeNull() {
        List<String> up = List.of("#1 PASSENGER_BOAT (UP)");
        List<String> down = List.of("#2 BARGE (DOWN)");
        List<String> chamber = List.of("#3 CARGO_SHIP (UP)");
        SimulationSnapshot sim = new SimulationSnapshot(5, LockPhase.BOARDING, 2.5, GateState.CLOSED, GateState.OPEN, null, up, down, chamber);

        assertNull(sim.currentDirection());
    }

    @Test
    void returnedListsCannotBeModified() {
        List<String> up = List.of("#1 PASSENGER_BOAT (UP)");
        List<String> down = List.of("#2 BARGE (DOWN)");
        List<String> chamber = List.of("#3 CARGO_SHIP (UP)");
        SimulationSnapshot snapshot = snapshotWith(up, down, chamber);

        assertThrows(UnsupportedOperationException.class, ()-> snapshot.upQueue().add("x"));
    }

    @Test
    void rejectsNullLists() {
        assertThrows(NullPointerException.class, () -> snapshotWith(null, List.of(), List.of()));
        assertThrows(NullPointerException.class, () -> snapshotWith(List.of(), null, List.of()));
        assertThrows(NullPointerException.class, () -> snapshotWith(List.of(), List.of(), null));

    }
}
