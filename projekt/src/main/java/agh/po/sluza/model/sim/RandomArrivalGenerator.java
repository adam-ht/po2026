package agh.po.sluza.model.sim;

import agh.po.sluza.model.ship.Ship;
import agh.po.sluza.model.ship.ShipFactory;

import java.util.List;

public class RandomArrivalGenerator implements ArrivalGenerator {
    public RandomArrivalGenerator(ShipFactory factory, long seed, double arrivalProbability) {

    }

    @Override
    public List<Ship> generate(int tick) {
        return List.of();
    }
}
