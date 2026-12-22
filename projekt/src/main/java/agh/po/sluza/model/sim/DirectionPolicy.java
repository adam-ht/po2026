package agh.po.sluza.model.sim;

import agh.po.sluza.model.ship.Direction;

import java.util.Optional;

public interface DirectionPolicy {
    Optional<Direction> chooseNext(int upQueueSize, int downQueueSize, Direction lastDirection);
}
