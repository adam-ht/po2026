package agh.po.sluza.model.ship;

class PassengerBoat extends AbstractShip {

    PassengerBoat(int id, Direction direction, int arrivalTick) {
        super(id, direction, arrivalTick);
    }

    @Override public ShipType getType() { return ShipType.PASSENGER_BOAT; }
    @Override public int getLength() { return 1; }
    @Override public int getWidth() { return 1; }
    @Override public int getBoardingTicks() { return 1; }
    @Override public int getBasePriority() { return 3; }
}
