package agh.po.sluza.model.lock;

import agh.po.sluza.model.ship.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ChamberTest {
    private Chamber chamber;
    private ShipFactory factory;

    private Ship ship(ShipType type, int arrivalTick) {
        return factory.create(type, Direction.UP, arrivalTick);
    }


    @BeforeEach
    void setUp() {
        chamber = new Chamber(0, 4, 1, 5, 15);
        factory = new ShipFactory();
    }

    @Test
    void waterStartsAtLowerLevel() {
        assertEquals(0.0, chamber.getWaterLevel(), 1e-9);
        assertTrue(chamber.isLevelWith(GateSide.LOWER));
        assertFalse(chamber.isLevelWith(GateSide.UPPER));
    }

    @Test
    void fillStepRaisesWaterByRatePerStep() {
        chamber.fillStep();
        chamber.fillStep();
        assertEquals(2.0, chamber.getWaterLevel(), 1e-9);
        assertFalse(chamber.isLevelWith(GateSide.LOWER));
        assertFalse(chamber.isLevelWith(GateSide.UPPER));
    }

    @Test
    void fillingStopsAtUpperLevel() {
        for (int i = 0; i < 10; i++) {
            chamber.fillStep();
        }
        assertEquals(4.0, chamber.getWaterLevel(), 1e-9);
        assertFalse(chamber.isLevelWith(GateSide.LOWER));
        assertTrue(chamber.isLevelWith(GateSide.UPPER));
    }

    @Test
    void drainStepLowersWaterByRatePerStep() {
        for (int i = 0; i < 10; i++) {
            chamber.fillStep();
        }
        assertEquals(4.0, chamber.getWaterLevel(), 1e-9);
        chamber.drainStep();
        assertEquals(3.0, chamber.getWaterLevel(), 1e-9);
        assertFalse(chamber.isLevelWith(GateSide.LOWER));
        assertFalse(chamber.isLevelWith(GateSide.UPPER));
    }

    @Test
    void drainingStopsAtLowerLevel() {
        for (int i = 0; i < 10; i++) {
            chamber.drainStep();
        }
        assertEquals(0.0, chamber.getWaterLevel(), 1e-9);
        assertTrue(chamber.isLevelWith(GateSide.LOWER));
        assertFalse(chamber.isLevelWith(GateSide.UPPER));
    }

    @Test
    void getLevelAtReturnsLevelOfGivenSide() {
        assertEquals(0.0, chamber.getLevelAt(GateSide.LOWER), 1e-9);
        assertEquals(4.0, chamber.getLevelAt(GateSide.UPPER), 1e-9);
    }

    @Test
    void constructorRejectsUpperLevelNotAboveLowerLevel() {
        assertThrows(IllegalArgumentException.class, () -> new Chamber(10, 10, 1, 5, 15));
        assertThrows(IllegalArgumentException.class, () -> new Chamber(10, 5, 1, 5, 15));
    }

    @Test
    void constructorRejectsNonPositiveLevelRate() {
        assertThrows(IllegalArgumentException.class, () -> new Chamber(0, 5, 0, 5, 15));
        assertThrows(IllegalArgumentException.class, () -> new Chamber(0, 5, -5, 5, 15));
    }

    // Tests for ships
    @Test
    void newChamberIsEmptyWithFullCapacity() {
        assertTrue(chamber.isEmpty());
        assertEquals(0, chamber.getUsedCapacity());
        assertEquals(5, chamber.getRemainingCapacity());
    }

    @Test
    void addingShipsIncreasesUsedCapacity() {
        Ship barge = ship(ShipType.BARGE, 0);
        chamber.add(barge);
        assertFalse(chamber.isEmpty());
        assertEquals(4, chamber.getUsedCapacity());
        assertEquals(1, chamber.getRemainingCapacity());
    }

    @Test
    void shipFillingRemainingSpaceExactlyIsAccepted() {
        Ship barge = ship(ShipType.BARGE, 0);
        Ship passenger = ship(ShipType.PASSENGER_BOAT, 0);
        chamber.add(barge);
        chamber.add(passenger);
        assertEquals(5, chamber.getUsedCapacity());
        assertEquals(0, chamber.getRemainingCapacity());
    }

    @Test
    void addShipThrowsExceptionIfShipIsTooLong() {
        Chamber shortChamber = new Chamber(1,5,1, 2, 10);
        Ship barge = ship(ShipType.BARGE, 0);
        assertThrows(IllegalStateException.class, () -> shortChamber.add(barge));
        assertEquals(2, shortChamber.getRemainingCapacity());
        assertEquals(0, shortChamber.getUsedCapacity());
    }

    @Test
    void addShipThrowsExceptionWhenNotEnoughSpace() {
        Ship barge = ship(ShipType.BARGE, 0);
        Ship passenger = ship(ShipType.PASSENGER_BOAT, 0);
        Ship cargo = ship(ShipType.CARGO_SHIP, 0);
        chamber.add(barge);
        chamber.add(passenger);
        assertThrows(IllegalStateException.class, () -> chamber.add(cargo));
        assertEquals(5, chamber.getUsedCapacity());
    }

    @Test
    void removeNextReturnsInBoardingOrder() {
        Chamber longerChamber = new Chamber(1, 5, 1, 10, 10);
        Ship barge = ship(ShipType.BARGE, 0);
        Ship passenger = ship(ShipType.PASSENGER_BOAT, 0);
        Ship cargo = ship(ShipType.CARGO_SHIP, 0);
        longerChamber.add(barge);
        longerChamber.add(passenger);
        longerChamber.add(cargo);
        assertSame(barge, longerChamber.removeNext());
        assertSame(passenger, longerChamber.removeNext());
        assertSame(cargo, longerChamber.removeNext());
        assertTrue(longerChamber.isEmpty());
    }

    @Test
    void removeNextFreesSpace() {
        Ship barge = ship(ShipType.BARGE, 0);
        Ship passenger = ship(ShipType.PASSENGER_BOAT, 0);
        chamber.add(barge);
        chamber.add(passenger);
        chamber.removeNext();
        assertEquals(4, chamber.getRemainingCapacity());
        assertEquals(1, chamber.getUsedCapacity());
    }

    @Test
    void removeNextThrowsExceptionIfChamberIsEmpty() {
        assertThrows(IllegalStateException.class, () -> chamber.removeNext());
    }

    @Test
    void getOccupantDescriptionsReturnsListInAddOrder() {
        Ship barge = ship(ShipType.BARGE, 0);
        Ship passenger = ship(ShipType.PASSENGER_BOAT, 0);
        chamber.add(barge);
        chamber.add(passenger);
        assertEquals(List.of(barge.getDescription(), passenger.getDescription()), chamber.getOccupantDescriptions());
    }

    @Test
    void modifyingReturnDoesntInterfereWithChamber() {
        Ship barge = ship(ShipType.BARGE, 0);
        Ship passenger = ship(ShipType.PASSENGER_BOAT, 0);
        chamber.add(barge);
        chamber.add(passenger);
        chamber.getOccupantDescriptions().clear();
        assertEquals(List.of(barge.getDescription(), passenger.getDescription()), chamber.getOccupantDescriptions());
        assertFalse(chamber.isEmpty());
    }

    @Test
    void constructorRejectsCapacityLessThanOne() {
        assertThrows(IllegalArgumentException.class, () -> new Chamber(0, 5, 1, 0, 15));
        assertThrows(IllegalArgumentException.class, () -> new Chamber(0, 5, 1, -1, 15));
    }

    @Test
    void addThrowsExceptionIfShipTooWide() {
        Chamber narrowerChamber = new Chamber(1, 5, 1, 10, 2);
        Ship barge = ship(ShipType.BARGE, 0);
        assertThrows(IllegalStateException.class, () -> narrowerChamber.add(barge));
        assertTrue(narrowerChamber.isEmpty());
    }

    @Test
    void addAcceptsShipWithMaxChamberWidth() {
        Chamber exactWidthChamber = new Chamber(1, 5, 1, 10, 4);
        Ship barge = ship(ShipType.BARGE, 0);
        exactWidthChamber.add(barge);
        assertFalse(exactWidthChamber.isEmpty());
        assertEquals(List.of(barge.getDescription()), exactWidthChamber.getOccupantDescriptions());
    }

    @Test
    void constructorRejectsWidthLessThanOne() {
        assertThrows(IllegalArgumentException.class, () -> new Chamber(0, 5, 1, 5, 0));
        assertThrows(IllegalArgumentException.class, () -> new Chamber(0, 5, 1, 5, -1));
    }

    @Test
    void widthIsSaved() {
        assertEquals(15, chamber.getWidth());
    }

    @Test
    void capacityIsSaved(){
        assertEquals(5, chamber.getCapacity());
    }
}
