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

    private void advanceOpening(Gate gate, LockPhase nextPhase) {
        if (gate.isOpen()) {
            phase = nextPhase;
        } else {
            gate.advance();
        }
    }

    private void advanceClosing(Gate gate, LockPhase nextPhase) {
        if (gate.isClosed()) {
            phase = nextPhase;
        } else {
            gate.advance();
        }
    }
    private void advanceLeveling(Gate gate, LockPhase nextPhase) {
        if (levelStep(gate.getSide())) {
            gate.startOpening();
            phase = nextPhase;
        }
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
            case LEVELING_TO_ENTRY  -> advanceLeveling(entryGate(), LockPhase.OPENING_ENTRY_GATE);
            case OPENING_ENTRY_GATE -> advanceOpening(entryGate(), LockPhase.BOARDING);
            case BOARDING -> advanceBoarding();
            case CLOSING_ENTRY_GATE -> advanceClosing(entryGate(), LockPhase.LEVELING_TO_EXIT);
            case LEVELING_TO_EXIT   -> advanceLeveling(exitGate(), LockPhase.OPENING_EXIT_GATE);
            case OPENING_EXIT_GATE  -> advanceOpening(exitGate(), LockPhase.UNBOARDING);
            case UNBOARDING -> advanceUnboarding();
            case CLOSING_EXIT_GATE  -> advanceClosing(exitGate(), LockPhase.WAITING);
        }
    }
}
