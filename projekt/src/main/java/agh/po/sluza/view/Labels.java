package agh.po.sluza.view;

import agh.po.sluza.model.lock.GateState;
import agh.po.sluza.model.lock.LockPhase;
import agh.po.sluza.model.ship.Direction;
import agh.po.sluza.model.ship.ShipType;

public final class Labels { // Polskie nazwy wspólne dla widoku konsolowego i okna

    private Labels() {
    }

    public static String describe(ShipType type) {
        return switch (type) {
            case PASSENGER_BOAT -> "łódź pasażerska";
            case CARGO_SHIP -> "statek towarowy";
            case BARGE -> "barka";
        };
    }

    public static String describe(Direction direction) {
        if (direction == null) { // Przed pierwszym cyklem
            return "-";
        }
        return switch (direction) {
            case UP -> "w górę";
            case DOWN -> "w dół";
        };
    }

    public static String describe(GateState state) {
        return switch (state) {
            case CLOSED -> "zamknięta";
            case OPENING -> "otwiera się";
            case OPEN -> "otwarta";
            case CLOSING -> "zamyka się";
        };
    }

    public static String describe(LockPhase phase) {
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
