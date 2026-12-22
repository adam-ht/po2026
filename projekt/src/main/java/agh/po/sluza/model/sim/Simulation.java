package agh.po.sluza.model.sim;

import agh.po.sluza.model.ship.Direction;
import agh.po.sluza.model.ship.ShipType;

public class Simulation {
    public void step() {
        throw new UnsupportedOperationException("TODO");
    }

    public void addShip(ShipType type, Direction direction) {
        throw new UnsupportedOperationException("TODO");
    }

    public SimulationSnapshot getSnapshot() {
        throw new UnsupportedOperationException("TODO");
    }

    public void addListener(LockListener listener) {
        throw new UnsupportedOperationException("TODO");
    }

    public int getTick() {
        throw new UnsupportedOperationException("TODO");
    }
}
