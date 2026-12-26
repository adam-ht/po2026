package agh.po.sluza.model.ship;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class ShipQueueTest {
    private static final int AGING_STEP = 10;
    private static final int ANY_SIZE = 100;

    private ShipFactory factory;
    private ShipQueue queue;

    @BeforeEach
    void setUp() {
        factory = new ShipFactory();
        queue = new ShipQueue(Direction.UP, AGING_STEP);
    }

    private Ship ship(ShipType type, int arrivalTick) {
        return factory.create(type, Direction.UP, arrivalTick);
    }

    @Test
    void newQueueIsEmpty(){
        assertEquals(0, queue.getSize());
        assertEquals(Direction.UP, queue.getDirection());
        assertTrue(queue.isEmpty());
    }

    @Test
    void enqueueEnlargesQueue() {
        Ship barge = ship(ShipType.BARGE, 0);
        Ship cargo = ship(ShipType.CARGO_SHIP, 0);
        Ship boat = ship(ShipType.PASSENGER_BOAT, 0);
        queue.enqueue(barge);
        queue.enqueue(cargo);
        queue.enqueue(boat);
        assertEquals(3, queue.getSize());
    }

    @Test
    void enqueueThrowsOnWrongDirection(){
        Ship boat = factory.create(ShipType.PASSENGER_BOAT, Direction.DOWN, 0);
        assertThrows(IllegalArgumentException.class, ()-> queue.enqueue(boat));
        assertEquals(0, queue.getSize());
    }

    @Test
    void enqueueThrowsOnNullShip() {
        assertThrows(NullPointerException.class, () -> queue.enqueue(null));
        assertEquals(0, queue.getSize());
    }

    @Test
    void constructorThrowsOnNullDirectionAndAgingStep() {
        assertThrows(NullPointerException.class, ()-> new ShipQueue(null, 1));
        assertThrows(IllegalArgumentException.class, ()-> new ShipQueue(Direction.DOWN, 0));
    }

    @Test
    void pollOnEmptyQueueReturnsEmpty() {
        assertTrue(queue.pollBestFitting(ANY_SIZE, ANY_SIZE, 5).isEmpty());
    }

    @Test
    void nothingFits() {
        Ship barge = ship(ShipType.BARGE, 0);
        Ship cargo = ship(ShipType.CARGO_SHIP, 0);
        Ship boat = ship(ShipType.PASSENGER_BOAT, 0);
        queue.enqueue(barge);
        queue.enqueue(cargo);
        queue.enqueue(boat);
        assertTrue(queue.pollBestFitting(0, 0, 5).isEmpty());
        assertEquals(3, queue.getSize());
    }

    @Test
    void pollReturnsShipWithHighestBasePriority() {
        Ship barge = ship(ShipType.BARGE, 0);
        Ship cargo = ship(ShipType.CARGO_SHIP, 0);
        Ship boat = ship(ShipType.PASSENGER_BOAT, 0);
        queue.enqueue(barge);
        queue.enqueue(cargo);
        queue.enqueue(boat);

        Optional<Ship> result = queue.pollBestFitting(ANY_SIZE, ANY_SIZE, 0);

        assertSame(boat, result.get());
        assertEquals(2, queue.getSize());
    }

    @Test
    void longWaitingShipOvertakesHigherBasePriorityShip() {
        Ship oldBarge = ship(ShipType.BARGE, 0);
        Ship newBoat = ship(ShipType.PASSENGER_BOAT, 30);
        queue.enqueue(newBoat);
        queue.enqueue(oldBarge);

        assertSame(oldBarge, queue.pollBestFitting(ANY_SIZE, ANY_SIZE, 30).get());
    }

    @Test
    void pollSkipsBetterShipThatDoesNotFit() {
        Ship oldBarge = ship(ShipType.BARGE, 0);
        Ship youngCargo = ship(ShipType.CARGO_SHIP, 30);
        queue.enqueue(oldBarge);
        queue.enqueue(youngCargo);

        Optional<Ship> result = queue.pollBestFitting(3, ANY_SIZE, 30);

        assertSame(youngCargo, result.get());
        assertEquals(1, queue.getSize());
    }

    @Test
    void pollSkipsBetterShipThatIsTooWide() {
        Ship oldBarge = ship(ShipType.BARGE, 0);
        Ship newBoat = ship(ShipType.PASSENGER_BOAT, 30);
        queue.enqueue(oldBarge);
        queue.enqueue(newBoat);

        assertSame(newBoat, queue.pollBestFitting(ANY_SIZE, 3, 30).get());
    }

    @Test
    void shipWithExactlyMaxWidthFits() {
        Ship cargo = ship(ShipType.CARGO_SHIP, 0);   // szerokość 3
        queue.enqueue(cargo);

        assertSame(cargo, queue.pollBestFitting(ANY_SIZE, 3, 0).get());
    }

    @Test
    void worsePriorityDoesNotWinJustBecauseItArrivedEarlier() {
        Ship barge = ship(ShipType.BARGE, 0);
        Ship boat = ship(ShipType.PASSENGER_BOAT, 5);
        queue.enqueue(boat);
        queue.enqueue(barge);

        assertSame(boat, queue.pollBestFitting(ANY_SIZE, ANY_SIZE, 5).get());
    }

    @Test
    void priorityTieIsBrokenByEarlierArrival() {
        Ship late = ship(ShipType.PASSENGER_BOAT, 3);
        Ship early = ship(ShipType.PASSENGER_BOAT, 1);
        queue.enqueue(late);
        queue.enqueue(early);

        assertSame(early, queue.pollBestFitting(ANY_SIZE, ANY_SIZE, 3).get());
    }

    @Test
    void arrivalTieIsBrokenBySmallerId() {
        Ship first = ship(ShipType.PASSENGER_BOAT, 2);
        Ship second = ship(ShipType.PASSENGER_BOAT, 2);
        queue.enqueue(second);
        queue.enqueue(first);

        assertSame(first, queue.pollBestFitting(ANY_SIZE, ANY_SIZE, 2).get());
    }

    @Test
    void descriptionsAreInArrivalOrderAndAreACopy() {
        Ship boat = ship(ShipType.PASSENGER_BOAT, 0);
        Ship barge = ship(ShipType.BARGE, 0);
        queue.enqueue(boat);
        queue.enqueue(barge);

        List<String> descriptions = queue.getDescriptions();
        assertEquals(List.of(boat.getDescription(), barge.getDescription()), descriptions);

        descriptions.clear();
        assertEquals(2, queue.getDescriptions().size());
    }
}
