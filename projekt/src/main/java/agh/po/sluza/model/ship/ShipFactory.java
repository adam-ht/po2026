package agh.po.sluza.model.ship;

import java.io.Serializable;
import java.util.Objects;

public class ShipFactory implements Serializable {
    private static final long serialVersionUID = 1L;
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
