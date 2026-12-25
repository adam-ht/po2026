package agh.po.sluza.model.sim;

import agh.po.sluza.model.lock.Lock;
import agh.po.sluza.model.lock.LockListener;
import agh.po.sluza.model.lock.LockPhase;
import agh.po.sluza.model.ship.Direction;
import agh.po.sluza.model.ship.Ship;
import agh.po.sluza.model.ship.ShipFactory;
import agh.po.sluza.model.ship.ShipType;

import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;

public class Simulation implements Serializable {
    private static final long serialVersionUID = 1L;
    private final Lock lock;
    private final DirectionPolicy policy;
    private final ShipFactory factory;
    private final ArrivalGenerator generator;

    public Simulation(Lock lock, DirectionPolicy policy, ShipFactory factory, ArrivalGenerator generator) {
        this.lock = Objects.requireNonNull(lock, "Lock cannot be null");
        this.policy = Objects.requireNonNull(policy, "DirectionPolicy cannot be null");
        this.factory = Objects.requireNonNull(factory, "ShipFactory cannot be null");
        this.generator = Objects.requireNonNull(generator, "ArrivalGenerator cannot be null");

    }

    public synchronized void step() {
        for(Ship ship : generator.generate(lock.getTick())) {
            lock.registerArrival(ship);
        }

        if(lock.getPhase() == LockPhase.WAITING) {
            Optional<Direction> next = policy.chooseNext(lock.getQueueSize(Direction.UP), lock.getQueueSize(Direction.DOWN), lock.getCurrentDirection());

            next.ifPresent(lock::startCycle);
        }
        lock.advance();
    }

    public synchronized void addShip(ShipType type, Direction direction) {
        Ship ship = factory.create(type, direction, lock.getTick());
        lock.registerArrival(ship);
    }

    public synchronized SimulationSnapshot getSnapshot() {
        return new SimulationSnapshot(lock.getTick(), lock.getPhase(), lock.getWaterLevel(), lock.getLowerGateState(), lock.getUpperGateState(), lock.getCurrentDirection(), lock.getQueueDescriptions(Direction.UP), lock.getQueueDescriptions(Direction.DOWN), lock.getChamberDescriptions());
    }

    public synchronized void addListener(LockListener listener) {
        lock.addListener(listener);
    }

    public synchronized int getTick() {
        return lock.getTick();
    }
}
