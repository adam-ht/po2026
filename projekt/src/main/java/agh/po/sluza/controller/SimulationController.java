package agh.po.sluza.controller;

import agh.po.sluza.model.sim.Simulation;
import agh.po.sluza.model.sim.SimulationRunner;
import agh.po.sluza.stats.Statistics;
import agh.po.sluza.view.SimulationView;

import java.util.Objects;
import java.util.Optional;

public class SimulationController {
    private final Simulation simulation;
    private final SimulationRunner runner;
    private final Statistics statistics;
    private final SimulationView view;
    private final CommandFactory commandFactory = new CommandFactory();
    private boolean running = false;

    public SimulationController(Simulation simulation, SimulationRunner runner, Statistics statistics, SimulationView view) {
        this.simulation = Objects.requireNonNull(simulation, "Simulation cannot be null");
        this.runner = Objects.requireNonNull(runner, "SimulationRunner cannot be null");
        this.statistics = Objects.requireNonNull(statistics, "Statistics cannot be null");
        this.view = Objects.requireNonNull(view, "SimulationView cannot be null");
    }

    public void start() {
        runner.start();
        running = true;
    }

    public void stop() {
        runner.stop();
        running = false;
    }

    public boolean isRunning() {
        return running;
    }

    public void processInput(String line) {
        if (line.isBlank()) {
            view.render(simulation.getSnapshot());
            return;
        }
        Optional<Command> command = commandFactory.create(line);
        if (command.isPresent()) {
            execute(command.get());
        } else {
            view.showMessage("Nieznane polecenie: " + line.trim() + " (wpisz help)");
        }
    }

    public void execute(Command command) {
        view.showMessage(command.execute(this));
    }

    public Simulation getSimulation() {
        return simulation;
    }

    public SimulationRunner getRunner() {
        return runner;
    }

    public Statistics getStatistics() {
        return statistics;
    }

    public SimulationView getView() {
        return view;
    }
}
