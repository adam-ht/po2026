package agh.po.sluza.model.lock;

import agh.po.sluza.model.ship.Direction;
import agh.po.sluza.model.ship.Ship;
import agh.po.sluza.model.ship.ShipQueue;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;

public class Lock implements Serializable {
    private static final long serialVersionUID = 1L;
    private final Gate upperGate;
    private final Gate lowerGate;
    private final Chamber chamber;
    private LockPhase phase = LockPhase.WAITING;
    private Direction currentDirection;
    private final ShipQueue upQueue;
    private final ShipQueue downQueue;
    private int tick = 0;
    private Ship boardingShip;
    private int boardingTicksLeft;
    private transient List<LockListener> listeners = new ArrayList<>();

    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
        listeners = new ArrayList<>();
    }

    private void notifyListeners(Consumer<LockListener> event) {
        listeners.forEach(event);
    }

    public Lock(Gate lower, Gate upper, Chamber chamber, int agingStep) {
        this.lowerGate = Objects.requireNonNull(lower);
        this.upperGate = Objects.requireNonNull(upper);
        this.chamber = Objects.requireNonNull(chamber);
        if(lower.getSide() != GateSide.LOWER || upper.getSide() != GateSide.UPPER){
            throw new IllegalArgumentException("Gates are in the wrong order");
        }
        this.upQueue = new ShipQueue(Direction.UP, agingStep);
        this.downQueue = new ShipQueue(Direction.DOWN, agingStep);
    }

    private ShipQueue queueFor(Direction direction) {
        return switch (direction) {
            case UP -> upQueue;
            case DOWN -> downQueue;
        };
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
        notifyListeners(l -> l.onCycleStarted(direction, tick));
    }

    public void addListener(LockListener listener){
        Objects.requireNonNull(listener, "Listener cannot be null");
        listeners.add(listener);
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

    private void continueBoarding() {
        boardingTicksLeft--;
        if(boardingTicksLeft == 0) {
            chamber.add(boardingShip);
            boardingShip.markBoarded(tick);
            notifyListeners(l -> l.onShipBoarded(boardingShip, tick));
            boardingShip = null;
        }
    }

    private void advanceBoarding(){
        if(boardingShip == null) {
            Optional<Ship> next = queueFor(currentDirection).pollBestFitting(chamber.getRemainingCapacity(), chamber.getWidth(), tick);
            if(next.isEmpty()) {
                entryGate().startClosing();
                phase = LockPhase.CLOSING_ENTRY_GATE;
                return;
            }
            boardingShip = next.get();
            boardingTicksLeft = boardingShip.getBoardingTicks();
        }
        continueBoarding();
    }

    private void advanceUnboarding(){
        if(chamber.isEmpty()){
            exitGate().startClosing();
            phase = LockPhase.CLOSING_EXIT_GATE;
            return;
        }
        Ship ship = chamber.removeNext();
        ship.markExited(tick);
        notifyListeners(l -> l.onShipExited(ship, tick));
    }

    public void registerArrival(Ship ship) {
        Objects.requireNonNull(ship, "Ship cannot be null");
        if (ship.getWidth() > chamber.getWidth()) {
            throw new IllegalArgumentException("Ship is too wide for chamber");
        }
        queueFor(ship.getDirection()).enqueue(ship);

        notifyListeners(l -> l.onShipArrived(ship, tick));
    }

    public int getQueueSize(Direction direction) {
        return queueFor(direction).getSize();
    }

    public int getTick() {
        return tick;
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
        tick++;
    }

    public Direction getCurrentDirection() {
        return currentDirection;
    }

    public double getWaterLevel() {
        return chamber.getWaterLevel();
    }

    public GateState getLowerGateState() {
        return lowerGate.getState();
    }

    public GateState getUpperGateState() {
        return upperGate.getState();
    }

    public List<String> getQueueDescriptions(Direction direction) {
        return switch (direction){
            case UP -> upQueue.getDescriptions();
            case DOWN -> downQueue.getDescriptions();
        };
    }

    public List<String> getChamberDescriptions() {
        return chamber.getOccupantDescriptions();
    }
}
