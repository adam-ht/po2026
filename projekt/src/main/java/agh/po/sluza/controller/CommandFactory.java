package agh.po.sluza.controller;

import agh.po.sluza.model.ship.Direction;
import agh.po.sluza.model.ship.ShipType;

import java.util.Locale;
import java.util.Optional;

public class CommandFactory {

    public Optional<Command> create(String line) {
        String[] words = line.trim().toLowerCase(Locale.ROOT).split("\\s+");
        if (words[0].equals("add")) {
            return createAddShip(words);
        }
        if (words.length != 1) {
            return Optional.empty();
        }
        return switch (words[0]) {
            case "pause" -> Optional.of(new PauseCommand());
            case "resume" -> Optional.of(new ResumeCommand());
            case "stats" -> Optional.of(new ShowStatsCommand());
            case "help" -> Optional.of(new HelpCommand());
            case "quit" -> Optional.of(new QuitCommand());
            default -> Optional.empty();
        };
    }

    private Optional<Command> createAddShip(String[] words) {
        if (words.length != 3) {
            return Optional.empty();
        }
        Direction direction = switch (words[1]) {
            case "up" -> Direction.UP;
            case "down" -> Direction.DOWN;
            default -> null;
        };
        ShipType type = switch (words[2]) {
            case "passenger" -> ShipType.PASSENGER_BOAT;
            case "cargo" -> ShipType.CARGO_SHIP;
            case "barge" -> ShipType.BARGE;
            default -> null;
        };
        if (direction == null || type == null) {
            return Optional.empty();
        }
        return Optional.of(new AddShipCommand(type, direction));
    }
}
