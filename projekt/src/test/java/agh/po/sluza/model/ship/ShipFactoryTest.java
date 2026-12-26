package agh.po.sluza.model.ship;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ShipFactoryTest {
    ShipFactory factory;

    @BeforeEach
    void setup(){
        factory = new ShipFactory();
    }

    @Test
    void passengerBoatHasExpectedParameters() {
        Ship ship = factory.create(ShipType.PASSENGER_BOAT, Direction.UP, 0);

        assertEquals(ShipType.PASSENGER_BOAT, ship.getType());
        assertEquals(1, ship.getLength());
        assertEquals(1, ship.getBoardingTicks());
        assertEquals(3, ship.getBasePriority());
        assertEquals(1, ship.getWidth());
    }

    @Test
    void cargoShipHasExpectedParameters() {
        Ship ship = factory.create(ShipType.CARGO_SHIP, Direction.UP, 0);

        assertEquals(ShipType.CARGO_SHIP, ship.getType());
        assertEquals(3, ship.getLength());
        assertEquals(3, ship.getBoardingTicks());
        assertEquals(2, ship.getBasePriority());
        assertEquals(3, ship.getWidth());
    }

    @Test
    void bargeHasExpectedParameters() {
        Ship ship = factory.create(ShipType.BARGE, Direction.UP, 0);

        assertEquals(ShipType.BARGE, ship.getType());
        assertEquals(4, ship.getLength());
        assertEquals(4, ship.getBoardingTicks());
        assertEquals(1, ship.getBasePriority());
        assertEquals(4, ship.getWidth());
    }

    @Test
    void idsAreAssignedSequentiallyStartingFromOne() {
        Ship ship1 = factory.create(ShipType.PASSENGER_BOAT, Direction.UP, 0);
        Ship ship2 = factory.create(ShipType.CARGO_SHIP, Direction.DOWN, 0);
        Ship ship3 = factory.create(ShipType.BARGE, Direction.UP, 0);

        assertEquals(1, ship1.getId());
        assertEquals(2, ship2.getId());
        assertEquals(3, ship3.getId());
    }

    @Test
    void shipKeepsDirectionAndArrivalTick() {
        Ship ship = factory.create(ShipType.CARGO_SHIP, Direction.DOWN, 7);

        assertEquals(Direction.DOWN, ship.getDirection());
        assertEquals(7, ship.getArrivalTick());
    }

    @Test
    void createRejectsNullTypeAndNullDirection() {
        assertThrows(NullPointerException.class, ()-> factory.create(null, Direction.DOWN, 7));
        assertThrows(NullPointerException.class, ()-> factory.create(ShipType.CARGO_SHIP, null, 5));
    }

    @Test
    void failedCreateDoesNotConsumeId() {
        assertThrows(NullPointerException.class, ()-> factory.create(null, Direction.DOWN, 6));
        Ship ship1 = factory.create(ShipType.BARGE, Direction.DOWN, 8);
        assertEquals(1, ship1.getId());
    }
}
