package agh.po.sluza.stats;

import agh.po.sluza.model.lock.LockListener;
import agh.po.sluza.model.ship.Direction;
import agh.po.sluza.model.ship.Ship;

import java.util.Objects;

public class Statistics implements LockListener {
    private int arrivedCount = 0;
    private int boardedCount = 0;
    private int exitedCount = 0;
    private int cycleCount = 0;
    private long totalWaitTime = 0;
    private long maxWaitTime = 0;

    @Override
    public synchronized void onShipArrived(Ship ship, int tick) {
        Objects.requireNonNull(ship, "Ship cannot be null");
        arrivedCount++;
    }

    @Override
    public synchronized void onShipBoarded(Ship ship, int tick) {
        Objects.requireNonNull(ship, "Ship cannot be null");
        int wait = tick - ship.getArrivalTick();
        totalWaitTime += wait;
        maxWaitTime = Math.max(maxWaitTime, wait);
        boardedCount++;
    }

    @Override
    public synchronized void onShipExited(Ship ship, int tick) {
        Objects.requireNonNull(ship, "Ship cannot be null");
        exitedCount++;
    }

    @Override
    public synchronized void onCycleStarted(Direction direction, int tick) {
        Objects.requireNonNull(direction, "Direction cannot be null");
        cycleCount++;
    }

    public synchronized int getArrivedCount() {
        return arrivedCount;
    }

    public synchronized int getBoardedCount() {
        return boardedCount;
    }

    public synchronized int getExitedCount() {
        return exitedCount;
    }

    public synchronized int getCycleCount() {
        return cycleCount;
    }

    public synchronized double getAverageWaitTime() {
        if (boardedCount == 0) {
            return 0.0;
        }
        return (double) totalWaitTime / boardedCount;
    }

    public synchronized double getMaxWaitTime() {
        return maxWaitTime;
    }
}
