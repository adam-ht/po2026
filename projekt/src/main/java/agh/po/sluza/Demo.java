package agh.po.sluza;

import agh.po.sluza.model.lock.Chamber;
import agh.po.sluza.model.lock.Gate;
import agh.po.sluza.model.lock.GateSide;
import agh.po.sluza.model.lock.Lock;
import agh.po.sluza.model.ship.Direction;
import agh.po.sluza.model.ship.Ship;
import agh.po.sluza.model.ship.ShipFactory;
import agh.po.sluza.model.ship.ShipType;
import agh.po.sluza.model.sim.AlternatingPolicy;
import agh.po.sluza.model.sim.ArrivalGenerator;
import agh.po.sluza.model.sim.RandomArrivalGenerator;
import agh.po.sluza.model.sim.Simulation;
import agh.po.sluza.stats.Statistics;

import java.util.List;

public class Demo {
    public static void main(String[] args) {
        Gate lowerGate = new Gate(GateSide.LOWER,5);
        Gate upperGate = new Gate(GateSide.UPPER,5);
        Chamber chamber = new Chamber(0, 5, 0.5, 10, 4);
        Lock lock = new Lock(lowerGate, upperGate, chamber, 1);
        AlternatingPolicy policy = new AlternatingPolicy();
        ShipFactory factory = new ShipFactory();
        ArrivalGenerator generator = tick -> {
            if (tick % 20 != 0) {
                return List.of();
            }
            ShipType type = ShipType.values()[(tick / 20) % 3];
            Direction direction = ((tick / 20) % 2 == 0) ? Direction.UP : Direction.DOWN;
            return List.of(factory.create(type, direction, tick));
        };
        Simulation simulation = new Simulation(lock, policy, factory, generator);
        Statistics statistics = new Statistics();

        simulation.addListener(statistics);
        for (int i = 0; i < 100; i++) {
            simulation.step();
            if (i % 10 == 0) {
                System.out.println(simulation.getSnapshot());
            }
        }

        System.out.println("Przybyło: " + statistics.getArrivedCount());
        System.out.println("Wsiadło: " + statistics.getBoardedCount());
        System.out.println("Wyszło: " + statistics.getExitedCount());
        System.out.println("Cykle: " + statistics.getCycleCount());
        System.out.println("Średni czas oczekiwania: " + statistics.getAverageWaitTime());
        System.out.println("Maks. czas oczekiwania: " + statistics.getMaxWaitTime());
    }
}
