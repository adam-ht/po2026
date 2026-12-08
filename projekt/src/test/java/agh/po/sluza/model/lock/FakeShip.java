package agh.po.sluza.model.lock;

import agh.po.sluza.model.ship.*;


class FakeShip implements Ship {
    private final int length;
    private final int width;
    private final String description;

    FakeShip(int length, int width, String description) {
        this.length = length;
        this.width = width;
        this.description = description;
    }
    @Override
    public int getLength() {
        return length;
    }

    @Override
    public int getWidth() { return width; }

    @Override
    public String getDescription() {
        return description;
    }

    @Override public int getId() { throw new UnsupportedOperationException(); }
    @Override public ShipType getType() { throw new UnsupportedOperationException(); }
    @Override public Direction getDirection() { throw new UnsupportedOperationException(); }
    @Override public int getArrivalTick() { throw new UnsupportedOperationException(); }
    @Override public int getBoardingTicks() { throw new UnsupportedOperationException(); }
    @Override public int getBasePriority() { throw new UnsupportedOperationException(); }
    @Override public int getEffectivePriority(int currentTick, int agingStep) { throw new UnsupportedOperationException(); }
    @Override public int getWaitingTime() { throw new UnsupportedOperationException(); }
    @Override public void markBoarded(int currentTick) { throw new UnsupportedOperationException(); }
    @Override public void markExited(int currentTick) { throw new UnsupportedOperationException(); }

}
