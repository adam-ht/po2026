package agh.po.sluza.model.ship;

import java.io.Serializable;

public interface Ship extends Serializable {
    int getId();
    ShipType getType();
    Direction getDirection();
    int getArrivalTick();
    int getBoardingTicks();
    int getBasePriority();

    int getExitedTick();

    int getEffectivePriority(int currentTick, int agingStep);
    int getWaitingTime();
    void markBoarded(int currentTick);
    void markExited(int currentTick);
    int getLength();
    int getWidth();
    String getDescription();
}
