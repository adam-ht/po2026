package agh.po.sluza.controller;

import agh.po.sluza.model.ship.Direction;
import agh.po.sluza.model.ship.ShipType;

import java.util.Objects;

public class AddShipCommand implements Command {
    private final ShipType type;
    private final Direction direction;

    public AddShipCommand(ShipType type, Direction direction) {
        this.type = Objects.requireNonNull(type, "Type cannot be null");
        this.direction = Objects.requireNonNull(direction, "Direction cannot be null");
    }

    @Override
    public String execute(SimulationController controller) {
        controller.getSimulation().addShip(type, direction);
        return "Dodano statek.";
    }
}
