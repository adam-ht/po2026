package agh.po.sluza.model.ship;

class CargoShip extends AbstractShip {

    CargoShip(int id, Direction direction, int arrivalTick) {
        super(id, direction, arrivalTick);
    }

    @Override public ShipType getType() { return ShipType.CARGO_SHIP; }
    @Override public int getLength() { return 1; }
    @Override public int getWidth() { return 3; }
    @Override public int getBoardingTicks() { return 1; }
    @Override public int getBasePriority() { return 3; }
}