package agh.po.sluza.model.ship;

import java.io.Serializable;
import java.util.Objects;

public abstract class AbstractShip implements Ship {
    private static final long serialVersionUID = 1L;
    private final int id;
    private final Direction direction;
    private final int arrivalTick;
    private Integer boardedTick;
    private Integer exitedTick;

    AbstractShip(int id, Direction direction, int arrivalTick) {
        if(arrivalTick < 0){
            throw new IllegalArgumentException("Arrival tick cannot be negative");
        }
        this.id = id;
        this.direction = Objects.requireNonNull(direction,"Direction cannot be null");
        this.arrivalTick = arrivalTick;
    }

    @Override public int getId() {
        return id;
    }
    @Override public Direction getDirection() {
        return direction;
    }
    @Override public int getArrivalTick() {
        return arrivalTick;
    }
    @Override public int getExitedTick() {
        if (exitedTick == null) {
            throw new IllegalStateException("Ship did not exit");
        }
        return exitedTick;
    }
    @Override public int getEffectivePriority(int currentTick, int agingStep) {
        if(agingStep <= 0 ){
            throw new IllegalArgumentException("Aging step cannot be negative or zero");
        } else if (currentTick < arrivalTick){
            throw new IllegalArgumentException("Current tick cannot be before arrival tick");
        }
        return getBasePriority() + (currentTick - arrivalTick) / agingStep;
    }
    @Override public int getWaitingTime() {
       if(boardedTick == null){
           throw new IllegalStateException("Ship did not board");
       }
        return boardedTick - arrivalTick;
    }
    @Override public void markBoarded(int currentTick) {
        if(boardedTick != null){
            throw new IllegalStateException("Ship is already boarded");
        }
        if(currentTick < arrivalTick){
            throw new IllegalArgumentException("Current tick cannot be before arrival tick");
        }
        boardedTick = currentTick;
    }
    @Override public void markExited(int currentTick) {
        if(boardedTick == null){
            throw new IllegalStateException("Ship did not board yet");
        }
        if(exitedTick != null){
            throw new IllegalStateException("Ship has exited already");
        }
        if(currentTick < boardedTick){
            throw new IllegalArgumentException("Current tick cannot be before boarded tick");
        }
        exitedTick = currentTick;
    }
    @Override public String getDescription() {
        return "#" + id + " " + getType() + " (" + direction + ")";
    }
}
