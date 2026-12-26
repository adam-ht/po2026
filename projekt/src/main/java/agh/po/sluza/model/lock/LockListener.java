package agh.po.sluza.model.lock;

import agh.po.sluza.model.ship.Direction;
import agh.po.sluza.model.ship.Ship;

import java.io.Serializable;

public interface LockListener {
    void onShipArrived(Ship ship, int tick);
    void onShipBoarded(Ship ship, int tick);
    void onShipExited(Ship ship, int tick);
    void onCycleStarted(Direction direction, int tick);
}
