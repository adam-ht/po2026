package agh.po.sluza.model.ship;

class Barge extends AbstractShip {

    Barge(int id, Direction direction, int arrivalTick) {
        super(id, direction, arrivalTick);
    }

    @Override public ShipType getType() { return ShipType.BARGE; }
    @Override public int getLength() { return 1; }
    @Override public int getWidth() { return 4; }
    @Override public int getBoardingTicks() { return 1; }
    @Override public int getBasePriority() { return 3; }
}