package agh.po.sluza.model.ship;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class ShipQueue implements Serializable {
    private static final long serialVersionUID = 1L;
    private final Direction direction;
    private final int agingStep;
    private final List<Ship> waitingShips = new ArrayList<>();

    public ShipQueue(Direction direction, int agingStep){
        if(agingStep < 1){
            throw new IllegalArgumentException("Aging step cannot be less than one");
        }
        this.agingStep = agingStep;
        this.direction = Objects.requireNonNull(direction, "Direction cannot be null");
    }

    private boolean isBetter(Ship candidate, Ship best, int currentTick) {
        int candidatePriority = candidate.getEffectivePriority(currentTick, agingStep);
        int bestPriority = best.getEffectivePriority(currentTick, agingStep);
        if(candidatePriority != bestPriority) {
            return candidatePriority > bestPriority;
        }
        if(candidate.getArrivalTick() != best.getArrivalTick()){
            return candidate.getArrivalTick() < best.getArrivalTick();
        }
        return candidate.getId() < best.getId();
    }

    public void enqueue(Ship ship) {
        Objects.requireNonNull(ship, "Ship cannot be null");
        if(ship.getDirection() != direction){
            throw new IllegalArgumentException("Ships direction must match queue direction");
        }
        waitingShips.add(ship);
    }

    public Optional<Ship> pollBestFitting(int maxLength, int maxWidth, int currentTick) {
        Ship best = null;
        for(Ship candidate : waitingShips){
            if(candidate.getLength() > maxLength || candidate.getWidth() > maxWidth){
                continue;
            }
            if(best == null || isBetter(candidate, best, currentTick)) {
                best = candidate;
            }
        }
        if(best == null){
            return Optional.empty();
        }
        waitingShips.remove(best);
        return Optional.of(best);
    }

    public int getSize(){
        return waitingShips.size();
    }

    public boolean isEmpty() {
        return waitingShips.isEmpty();
    }

    public Direction getDirection() {
        return direction;
    }

    public List<String> getDescriptions(){
        List<String> descriptions = new ArrayList<>();
        for(Ship ship : waitingShips){
            descriptions.add(ship.getDescription());
        }
        return descriptions;
    }
}
