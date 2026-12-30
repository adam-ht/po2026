package agh.po.sluza.app;

import agh.po.sluza.controller.SimulationController;
import agh.po.sluza.model.lock.Chamber;
import agh.po.sluza.model.lock.Gate;
import agh.po.sluza.model.lock.GateSide;
import agh.po.sluza.model.lock.Lock;
import agh.po.sluza.model.ship.ShipFactory;
import agh.po.sluza.model.sim.AlternatingPolicy;
import agh.po.sluza.model.sim.RandomArrivalGenerator;
import agh.po.sluza.model.sim.Simulation;
import agh.po.sluza.model.sim.SimulationRunner;
import agh.po.sluza.stats.Statistics;
import agh.po.sluza.view.SimulationView;

class SimulationSetup { // Parametry i budowa symulacji, wspólne dla okna i konsoli
    static final double LOWER_LEVEL = 0;
    static final double UPPER_LEVEL = 4;
    static final int CHAMBER_CAPACITY = 8;
    private static final int CHAMBER_WIDTH = 5;
    private static final double LEVEL_RATE_PER_TICK = 0.5;
    private static final int GATE_TICKS = 4;
    private static final int AGING_STEP = 10;
    private static final long SEED = 42;
    private static final double ARRIVAL_PROBABILITY = 0.03;
    private static final long TICK_MILLIS = 250;

    private final RandomArrivalGenerator generator;
    private final Simulation simulation;

    SimulationSetup() {
        Gate lowerGate = new Gate(GateSide.LOWER, GATE_TICKS);
        Gate upperGate = new Gate(GateSide.UPPER, GATE_TICKS);
        Chamber chamber = new Chamber(LOWER_LEVEL, UPPER_LEVEL, LEVEL_RATE_PER_TICK, CHAMBER_CAPACITY, CHAMBER_WIDTH);
        Lock lock = new Lock(lowerGate, upperGate, chamber, AGING_STEP);
        ShipFactory factory = new ShipFactory();
        this.generator = new RandomArrivalGenerator(factory, SEED, ARRIVAL_PROBABILITY);
        this.simulation = new Simulation(lock, new AlternatingPolicy(), factory, generator);
    }

    SimulationController createController(SimulationView view) {
        Statistics statistics = new Statistics();
        simulation.addListener(statistics);
        simulation.addListener(view);
        return new SimulationController(simulation, new SimulationRunner(simulation, TICK_MILLIS), statistics, view);
    }

    RandomArrivalGenerator getGenerator() {
        return generator;
    }
}
