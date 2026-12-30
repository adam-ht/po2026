package agh.po.sluza.controller;

import agh.po.sluza.model.lock.Chamber;
import agh.po.sluza.model.lock.Gate;
import agh.po.sluza.model.lock.GateSide;
import agh.po.sluza.model.lock.Lock;
import agh.po.sluza.model.ship.ShipFactory;
import agh.po.sluza.model.sim.AlternatingPolicy;
import agh.po.sluza.model.sim.Simulation;
import agh.po.sluza.model.sim.SimulationRunner;
import agh.po.sluza.stats.Statistics;
import agh.po.sluza.view.ConsoleView;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.function.BooleanSupplier;

import static org.junit.jupiter.api.Assertions.*;

class SimulationControllerTest {
    private ByteArrayOutputStream buffer;
    private Simulation simulation;
    private SimulationController controller;

    @BeforeEach
    void setUp() {
        Lock lock = new Lock(new Gate(GateSide.LOWER, 2), new Gate(GateSide.UPPER, 2),
                new Chamber(0, 4, 0.5, 8, 5), 10);
        simulation = new Simulation(lock, new AlternatingPolicy(), new ShipFactory(), tick -> List.of());
        Statistics statistics = new Statistics();
        simulation.addListener(statistics);
        buffer = new ByteArrayOutputStream();
        controller = new SimulationController(simulation, new SimulationRunner(simulation, 1), statistics,
                new ConsoleView(new PrintStream(buffer, true, StandardCharsets.UTF_8)));
    }

    @AfterEach
    void tearDown() {
        controller.stop();
    }

    private String output() {
        return buffer.toString(StandardCharsets.UTF_8);
    }

    private void waitUntil(BooleanSupplier condition) throws InterruptedException {
        long deadline = System.currentTimeMillis() + 2000;
        while (!condition.getAsBoolean()) {
            if (System.currentTimeMillis() > deadline) {
                fail("Condition not met within 2 seconds");
            }
            Thread.sleep(1);
        }
    }

    @Test
    void addPutsShipInQueueOfGivenDirection() {
        controller.processInput("add up cargo");
        controller.processInput("add down barge");

        assertEquals(List.of("#1 CARGO_SHIP (UP)"), simulation.getSnapshot().upQueue());
        assertEquals(List.of("#2 BARGE (DOWN)"), simulation.getSnapshot().downQueue());
    }

    @Test
    void emptyLineShowsState() {
        controller.processInput("");
        assertTrue(output().contains("=== Takt 0 |"));
    }

    @Test
    void statsShowsCurrentStatistics() {
        controller.processInput("add up cargo");
        controller.processInput("stats");
        assertTrue(output().contains("Przybyło: 1"));
    }

    @Test
    void unknownCommandShowsMessageAndChangesNothing() {
        controller.processInput("add up tank");
        assertTrue(output().contains("Nieznane polecenie: add up tank"));
        assertTrue(simulation.getSnapshot().upQueue().isEmpty());
    }

    @Test
    void pauseStopsStepsAndResumeContinuesThem() throws InterruptedException {
        controller.start();
        waitUntil(() -> simulation.getTick() > 0);

        controller.processInput("pause");
        Thread.sleep(50);
        int tickAfterPause = simulation.getTick();
        Thread.sleep(50);
        assertEquals(tickAfterPause, simulation.getTick());

        controller.processInput("resume");
        waitUntil(() -> simulation.getTick() > tickAfterPause);
    }

    @Test
    void quitStopsSimulation() {
        assertFalse(controller.isRunning());
        controller.start();
        assertTrue(controller.isRunning());
        controller.processInput("quit");
        assertFalse(controller.isRunning());
    }
}
