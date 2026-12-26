package agh.po.sluza.model.sim;

import agh.po.sluza.model.lock.LockPhase;
import agh.po.sluza.model.lock.GateState;
import agh.po.sluza.model.ship.Direction;

import java.util.List;

public record SimulationSnapshot(
        int tick,
        LockPhase phase,
        double waterLevel,
        GateState lowerGateState,
        GateState upperGateState,
        Direction currentDirection,       // null before first cycle
        List<String> upQueue,
        List<String> downQueue,
        List<String> chamberOccupants)
{

    public SimulationSnapshot {
            upQueue = List.copyOf(upQueue);
            downQueue = List.copyOf(downQueue);
            chamberOccupants = List.copyOf(chamberOccupants);
    }
}
