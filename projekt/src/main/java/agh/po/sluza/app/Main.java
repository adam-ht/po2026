package agh.po.sluza.app;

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
import agh.po.sluza.view.ConsoleView;
import agh.po.sluza.view.SimulationView;

import java.io.IOException;

public class Main {
    private static final long SEED = 42;
    private static final double ARRIVAL_PROBABILITY = 0.05;
    private static final long TICK_MILLIS = 200;
    private static final long REFRESH_MILLIS = 1000;
    private static final int MAX_TICKS = 300;

    public static void main(String[] args) throws IOException, InterruptedException {
        Simulation simulation = createSimulation();
        Statistics statistics = new Statistics();
        SimulationView view = new ConsoleView(System.out);
        simulation.addListener(statistics);
        simulation.addListener(view);

        view.showMessage("Symulator śluzy wodnej. Enter kończy symulację.");
        SimulationRunner runner = new SimulationRunner(simulation, TICK_MILLIS);
        runner.start();
        while (simulation.getTick() < MAX_TICKS && System.in.available() == 0) {
            view.render(simulation.getSnapshot());
            Thread.sleep(REFRESH_MILLIS);
        }
        runner.stop();

        view.render(simulation.getSnapshot());
        showStatistics(view, statistics);
    }

    private static Simulation createSimulation() {
        Gate lowerGate = new Gate(GateSide.LOWER, 2);
        Gate upperGate = new Gate(GateSide.UPPER, 2);
        Chamber chamber = new Chamber(0, 4, 0.5, 8, 5);
        Lock lock = new Lock(lowerGate, upperGate, chamber, 10);
        ShipFactory factory = new ShipFactory();
        return new Simulation(lock, new AlternatingPolicy(), factory,
                new RandomArrivalGenerator(factory, SEED, ARRIVAL_PROBABILITY));
    }

    private static void showStatistics(SimulationView view, Statistics statistics) {
        view.showMessage("");
        view.showMessage("=== Statystyki ===");
        view.showMessage("  Przybyło: " + statistics.getArrivedCount());
        view.showMessage("  Wpłynęło do komory: " + statistics.getBoardedCount());
        view.showMessage("  Opuściło śluzę: " + statistics.getExitedCount());
        view.showMessage("  Cykle: " + statistics.getCycleCount());
        view.showMessage(String.format("  Średni czas oczekiwania: %.1f", statistics.getAverageWaitTime()));
        view.showMessage("  Maks. czas oczekiwania: " + statistics.getMaxWaitTime());
    }
}
