package agh.po.sluza.model.sim;

import java.util.Objects;

import static java.lang.Thread.sleep;

public class SimulationRunner implements Runnable{
    private volatile long delayMillis;
    private final Simulation simulation;
    private volatile boolean running;
    private volatile boolean paused;

    @Override
    public void run() {
        while(running) {
            if(!paused && running) {
                simulation.step();
            }
            try {
                sleep(delayMillis);
            } catch (InterruptedException e) {
                running = false;
                Thread.currentThread().interrupt();
            }
        }
    }

    public SimulationRunner(Simulation simulation, long delayMillis) {
        this.simulation = Objects.requireNonNull(simulation, "Simulation must not be null");
        setDelayMillis(delayMillis);
    }

    public long getDelayMillis() {
        return delayMillis;
    }

    public final void setDelayMillis(long delayMillis) {
        if (delayMillis < 0) throw new IllegalArgumentException("Delay must not be negative");
        this.delayMillis = delayMillis;
    }

    public void start() {
        if (running) {
            throw new IllegalStateException("Simulation is already running");
        }
        Thread thread = new Thread(this);
        running = true;
        paused = false;
        thread.setDaemon(true);
        thread.start();
    }

    public void stop() {
        running = false;
    }

    public void pause() {
        paused = true;
    }

    public void resume() {
        paused = false;
    }
}
