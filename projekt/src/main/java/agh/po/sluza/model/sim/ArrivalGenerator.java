package agh.po.sluza.model.sim;

import agh.po.sluza.model.ship.Ship;
import java.util.List;

public interface ArrivalGenerator {
    List<Ship> generate(int tick);
}
