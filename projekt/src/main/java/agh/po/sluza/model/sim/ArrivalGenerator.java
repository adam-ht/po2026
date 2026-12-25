package agh.po.sluza.model.sim;

import agh.po.sluza.model.ship.Ship;

import java.io.Serializable;
import java.util.List;

public interface ArrivalGenerator extends Serializable {
    List<Ship> generate(int tick);
}
