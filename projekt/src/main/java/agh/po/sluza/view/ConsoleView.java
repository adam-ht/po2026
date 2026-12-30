package agh.po.sluza.view;

import agh.po.sluza.model.lock.GateState;
import agh.po.sluza.model.lock.LockPhase;
import agh.po.sluza.model.ship.Direction;
import agh.po.sluza.model.ship.Ship;
import agh.po.sluza.model.sim.SimulationSnapshot;

import java.io.PrintStream;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class ConsoleView implements SimulationView {
    private final PrintStream output;

    public ConsoleView(PrintStream output) {
        this.output = Objects.requireNonNull(output, "Output cannot be null");
    }

    @Override
    public void render(SimulationSnapshot snapshot) {
        // Jeden println na całość, żeby zdarzenia z wątku symulacji nie rozdzieliły stanu
        output.println(String.join(System.lineSeparator(),
                "",
                String.format("=== Takt %d | %s | kierunek: %s ===", snapshot.tick(),
                        describe(snapshot.phase()), describe(snapshot.currentDirection())),
                String.format(Locale.ROOT, "  Woda: %.1f | brama dolna: %s | brama górna: %s", snapshot.waterLevel(),
                        describe(snapshot.lowerGateState()), describe(snapshot.upperGateState())),
                "  Komora:         " + describe(snapshot.chamberOccupants()),
                "  Kolejka w górę: " + describe(snapshot.upQueue()),
                "  Kolejka w dół:  " + describe(snapshot.downQueue())));
    }

    @Override
    public void showMessage(String text) {
        output.println(text);
    }

    @Override
    public void onShipArrived(Ship ship, int tick) {
        showEvent(tick, "przybył statek " + ship.getDescription());
    }

    @Override
    public void onShipBoarded(Ship ship, int tick) {
        showEvent(tick, "do komory wpłynął " + ship.getDescription());
    }

    @Override
    public void onShipExited(Ship ship, int tick) {
        showEvent(tick, "śluzę opuścił " + ship.getDescription());
    }

    @Override
    public void onCycleStarted(Direction direction, int tick) {
        showEvent(tick, "nowy cykl, kierunek: " + describe(direction));
    }

    private void showEvent(int tick, String text) {
        output.println("  [" + tick + "] " + text);
    }

    private String describe(List<String> ships) {
        return ships.isEmpty() ? "-" : String.join(", ", ships);
    }

    private String describe(Direction direction) {
        if (direction == null) { // Przed pierwszym cyklem
            return "-";
        }
        return switch (direction) {
            case UP -> "w górę";
            case DOWN -> "w dół";
        };
    }

    private String describe(GateState state) {
        return switch (state) {
            case CLOSED -> "zamknięta";
            case OPENING -> "otwiera się";
            case OPEN -> "otwarta";
            case CLOSING -> "zamyka się";
        };
    }

    private String describe(LockPhase phase) {
        return switch (phase) {
            case WAITING -> "oczekiwanie na statki";
            case LEVELING_TO_ENTRY -> "wyrównywanie wody do wejścia";
            case OPENING_ENTRY_GATE -> "otwieranie bramy wejściowej";
            case BOARDING -> "wpływanie statków";
            case CLOSING_ENTRY_GATE -> "zamykanie bramy wejściowej";
            case LEVELING_TO_EXIT -> "wyrównywanie wody do wyjścia";
            case OPENING_EXIT_GATE -> "otwieranie bramy wyjściowej";
            case UNBOARDING -> "wypływanie statków";
            case CLOSING_EXIT_GATE -> "zamykanie bramy wyjściowej";
        };
    }
}
