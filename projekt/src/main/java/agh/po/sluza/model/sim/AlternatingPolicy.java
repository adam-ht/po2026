package agh.po.sluza.model.sim;

import agh.po.sluza.model.ship.Direction;

import java.io.Serializable;
import java.util.Optional;

public class AlternatingPolicy implements DirectionPolicy, Serializable {
    private static final long serialVersionUID = 1L;
    @Override
    public Optional<Direction> chooseNext(int upQueueSize, int downQueueSize, Direction lastDirection) {
        if(upQueueSize < 0 || downQueueSize < 0){
            throw new IllegalArgumentException("Queue sizes cannot be negative");
        }
        if(upQueueSize == 0 && downQueueSize == 0) {
            return Optional.empty();
        }
        if(lastDirection == null) {
            return Optional.of(upQueueSize > 0 ? Direction.UP : Direction.DOWN);
        }
        Direction opposite = lastDirection.getOpposite();
        if (sizeFor(opposite, upQueueSize, downQueueSize) > 0) {
            return Optional.of(opposite);
        }
        return Optional.of(lastDirection);
    }

    private int sizeFor(Direction direction, int upQueueSize, int downQueueSize) {
        return switch (direction) {
            case UP -> upQueueSize;
            case DOWN -> downQueueSize;
        };
    }
}
