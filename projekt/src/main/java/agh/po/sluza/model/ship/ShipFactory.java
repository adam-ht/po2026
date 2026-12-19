package agh.po.sluza.model.ship;

import java.util.Objects;

public class ShipFactory {
    private int nextId = 1;

    public Ship create(ShipType type, Direction direction, int currentTick){
        Objects.requireNonNull(type, "Type cannot be null");
        Objects.requireNonNull(direction, "Direction cannot be null");

        return switch(type){
            case PASSENGER_BOAT -> new PassengerBoat(nextId++, direction, currentTick);
            case CARGO_SHIP -> new CargoShip(nextId++, direction, currentTick);
            case BARGE -> new Barge(nextId++, direction, currentTick);
        };
    }
}
