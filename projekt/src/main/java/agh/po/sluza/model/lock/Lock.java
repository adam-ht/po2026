package agh.po.sluza.model.lock;

import agh.po.sluza.model.ship.Direction;

import java.util.Objects;

public class Lock {
    private final Gate upperGate;
    private final Gate lowerGate;
    private final Chamber chamber;
    private LockPhase phase = LockPhase.WAITING;
    private Direction currentDirection;

    public Lock(Gate lower, Gate upper, Chamber chamber) {
        this.lowerGate = Objects.requireNonNull(lower);
        this.upperGate = Objects.requireNonNull(upper);
        this.chamber = Objects.requireNonNull(chamber);

        if(lower.getSide() != GateSide.LOWER || upper.getSide() != GateSide.UPPER){
            throw new IllegalArgumentException("Gates are in the wrong order");
        }
    }

    public LockPhase getPhase() {
        return phase;
    }

    private Gate entryGate() {
        if(currentDirection == Direction.UP){
            return lowerGate;
        }
        return upperGate;
    }

    private Gate exitGate() {
        if(currentDirection == Direction.UP){
            return upperGate;
        }
        return lowerGate;
    }

    public void startCycle(Direction direction){
        if(phase != LockPhase.WAITING){
            throw new IllegalStateException("Gate is not ready to startCycle");
        }
        this.currentDirection = Objects.requireNonNull(direction);
        this.phase = LockPhase.LEVELING_TO_ENTRY;
    }

    private boolean levelStep(GateSide target){
        if(chamber.isLevelWith(target)){
            return true;
        }
        if(chamber.getLevelAt(target) > chamber.getWaterLevel()){
            chamber.fillStep();
        } else {
            chamber.drainStep();
        }
        return false;
    }

    private void advanceLevelingToEntry(){
        if(levelStep(entryGate().getSide())){
            entryGate().startOpening();
            phase = LockPhase.OPENING_ENTRY_GATE;
        }
    }

    private void advanceLevelingToExit() {
        if(levelStep(exitGate().getSide())){
            exitGate().startOpening();
            phase = LockPhase.OPENING_EXIT_GATE;
        }
    }

    private void advanceOpeningEntryGate(){
        if(entryGate().isOpen()){
            phase = LockPhase.BOARDING;
        } else {
            entryGate().advance();
        }
    }

    private void advanceClosingEntryGate(){
        if(entryGate().isClosed()){
            phase = LockPhase.LEVELING_TO_EXIT;
        } else {
            entryGate().advance();
        }
    }

    private void advanceOpeningExitGate() {
        if(exitGate().isOpen()){
            phase = LockPhase.UNBOARDING;
        } else {
            exitGate().advance();
        }
    }

    private void advanceBoarding(){
        entryGate().startClosing();
        phase = LockPhase.CLOSING_ENTRY_GATE;
    }

    private void advanceUnboarding(){
        exitGate().startClosing();
        phase = LockPhase.CLOSING_EXIT_GATE;
    }

    private void advanceClosingExitGate() {
        if(exitGate().isClosed()){
            phase = LockPhase.WAITING;
        } else {
            exitGate().advance();
        }
    }

    public void advance() {
        switch (phase){
            case WAITING -> {}
            case LEVELING_TO_ENTRY -> advanceLevelingToEntry();
            case OPENING_ENTRY_GATE -> advanceOpeningEntryGate();
            case BOARDING -> advanceBoarding();
            case CLOSING_ENTRY_GATE -> advanceClosingEntryGate();
            case LEVELING_TO_EXIT -> advanceLevelingToExit();
            case OPENING_EXIT_GATE -> advanceOpeningExitGate();
            case UNBOARDING -> advanceUnboarding();
            case CLOSING_EXIT_GATE -> advanceClosingExitGate();
        }
    }
}
