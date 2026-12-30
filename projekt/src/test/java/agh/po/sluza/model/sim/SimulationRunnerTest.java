package agh.po.sluza.model.sim;

import agh.po.sluza.model.lock.Chamber;
import agh.po.sluza.model.lock.Gate;
import agh.po.sluza.model.lock.GateSide;
import agh.po.sluza.model.lock.Lock;
import agh.po.sluza.model.ship.ShipFactory;
import org.junit.jupiter.api.*;

import java.util.List;
import java.util.function.BooleanSupplier;

import static org.junit.jupiter.api.Assertions.*;

public class SimulationRunnerTest {
    private Gate lowerGate;
    private Gate upperGate;
    private Chamber chamber;
    private Lock lock;
    private ShipFactory factory;
    private Simulation simulation;
    private SimulationRunner runner;

    private void waitUntil(BooleanSupplier condition) throws InterruptedException {
        long deadline = System.currentTimeMillis() + 2000;
        while (!condition.getAsBoolean()) {
            if (System.currentTimeMillis() > deadline) {
                fail("Condition not met within 2 seconds");
            }
            Thread.sleep(1);
        }
    }

    @BeforeEach
    void setUp() {
        lowerGate = new Gate(GateSide.LOWER, 2);
        upperGate = new Gate(GateSide.UPPER, 2);
        chamber = new Chamber(0.0, 4.0, 0.5, 8, 5);
        lock = new Lock(lowerGate, upperGate, chamber, 1);
        factory = new ShipFactory();
        simulation = new Simulation(lock, new AlternatingPolicy(), factory, tick -> List.of());
        runner = new SimulationRunner(simulation, 1);
    }

    @AfterEach
    void tearDown() {
        runner.stop();
    }

    @Test
    void constructorThrowsOnNullSimulation() {
        assertThrows(NullPointerException.class, () -> new SimulationRunner(null, 1));
    }

    @Test
    void constructorThrowsOnNegativeDelay() {
        assertThrows(IllegalArgumentException.class, () -> new SimulationRunner(simulation, -1));
    }

    @Test
    void setDelayMillisChangesDelay() {
        runner.setDelayMillis(20);
        assertEquals(20, runner.getDelayMillis());
        assertThrows(IllegalArgumentException.class, () -> runner.setDelayMillis(-1));
        assertEquals(20, runner.getDelayMillis());
    }

    @Test
    void pauseStopsSteps() throws InterruptedException {
        runner.start();
        waitUntil(() -> simulation.getTick() > 0);

        runner.pause();
        Thread.sleep(50);
        int tickAfterPause = simulation.getTick();
        Thread.sleep(50);

        assertEquals(tickAfterPause, simulation.getTick());
    }

    @Test
    void resumeContinuesSteps() throws InterruptedException {
        runner.start();
        waitUntil(() -> simulation.getTick() > 0);
        runner.pause();
        Thread.sleep(50);
        int tickAfterPause = simulation.getTick();

        runner.resume();

        waitUntil(() -> simulation.getTick() > tickAfterPause);
    }

    @Test
    void runnerAdvancesSimulation() throws InterruptedException {
        runner.start();
        waitUntil(() -> simulation.getTick() > 5);
    }

    @Test
    void stopStopsSteps() throws InterruptedException {
        runner.start();
        waitUntil(() -> simulation.getTick() > 5);

        runner.stop();
        Thread.sleep(50);
        int tickAfterStart = simulation.getTick();
        Thread.sleep(100);

        assertEquals(tickAfterStart, simulation.getTick());
    }

    @Test
    void startThrowsOnSecondThread() {
        runner.start();
        assertThrows(IllegalStateException.class, runner::start);
    }
}
