package agh.po.sluza.view;

import agh.po.sluza.model.lock.GateState;
import agh.po.sluza.model.lock.LockPhase;
import agh.po.sluza.model.ship.Direction;
import agh.po.sluza.model.ship.Ship;
import agh.po.sluza.model.ship.ShipFactory;
import agh.po.sluza.model.ship.ShipType;
import agh.po.sluza.model.sim.SimulationSnapshot;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ConsoleViewTest {
    private ByteArrayOutputStream buffer;
    private ConsoleView view;

    @BeforeEach
    void setUp() {
        buffer = new ByteArrayOutputStream();
        view = new ConsoleView(new PrintStream(buffer, true, StandardCharsets.UTF_8));
    }

    private List<String> lines() {
        return buffer.toString(StandardCharsets.UTF_8).lines().toList();
    }

    @Test
    void constructorRejectsNullOutput() {
        assertThrows(NullPointerException.class, () -> new ConsoleView(null));
    }

    @Test
    void renderShowsWholeState() {
        view.render(new SimulationSnapshot(42, LockPhase.BOARDING, 0.5, GateState.OPEN, GateState.CLOSED,
                Direction.UP, List.of("A", "B"), List.of(), List.of("C")));

        assertEquals(List.of(
                "",
                "=== Takt 42 | wpływanie statków | kierunek: w górę ===",
                "  Woda: 0.5 | brama dolna: otwarta | brama górna: zamknięta",
                "  Komora:         C",
                "  Kolejka w górę: A, B",
                "  Kolejka w dół:  -"), lines());
    }

    @Test
    void renderAcceptsMissingDirectionBeforeFirstCycle() {
        view.render(new SimulationSnapshot(0, LockPhase.WAITING, 0, GateState.CLOSED, GateState.CLOSED,
                null, List.of(), List.of(), List.of()));

        assertEquals("=== Takt 0 | oczekiwanie na statki | kierunek: - ===", lines().get(1));
    }

    @Test
    void eventsShowTickAndDescription() {
        Ship ship = new ShipFactory().create(ShipType.BARGE, Direction.DOWN, 3);

        view.onShipArrived(ship, 3);
        view.onCycleStarted(Direction.DOWN, 4);
        view.onShipBoarded(ship, 5);
        view.onShipExited(ship, 6);

        assertEquals(List.of(
                "  [3] przybył statek " + ship.getDescription(),
                "  [4] nowy cykl, kierunek: w dół",
                "  [5] do komory wpłynął " + ship.getDescription(),
                "  [6] śluzę opuścił " + ship.getDescription()), lines());
    }

    @Test
    void showMessagePrintsText() {
        view.showMessage("Test");
        assertEquals(List.of("Test"), lines());
    }
}
