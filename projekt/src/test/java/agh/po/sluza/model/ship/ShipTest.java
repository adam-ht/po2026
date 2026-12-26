package agh.po.sluza.model.ship;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ShipTest {

    private PassengerBoat boatArrivingAt(int arrivalTick) {
        return new PassengerBoat(1, Direction.UP, arrivalTick);
    }

    @Test
    void effectivePriorityEqualsBasePriorityOnArrival() {
        PassengerBoat boat = boatArrivingAt(10);

        assertEquals(boat.getBasePriority(), boat.getEffectivePriority(10, 5));
    }

    @Test
    void effectivePriorityGrowsByOnePerAgingStep() {
        PassengerBoat boat = boatArrivingAt(10);
        int base = boat.getBasePriority();

        assertEquals(base, boat.getEffectivePriority(14, 5));      // 4 takty: jeszcze bez przyrostu
        assertEquals(base + 1, boat.getEffectivePriority(15, 5));  // pełny krok
        assertEquals(base + 2, boat.getEffectivePriority(20, 5));
    }

    @Test
    void effectivePriorityRejectsNonPositiveAgingStep() {
        PassengerBoat boat = boatArrivingAt(0);

        assertThrows(IllegalArgumentException.class, () -> boat.getEffectivePriority(5, 0));
        assertThrows(IllegalArgumentException.class, () -> boat.getEffectivePriority(5, -3));
    }

    @Test
    void effectivePriorityRejectsTickBeforeArrival() {
        PassengerBoat boat = boatArrivingAt(10);

        assertThrows(IllegalArgumentException.class, () -> boat.getEffectivePriority(9, 5));
    }

    @Test
    void waitingTimeIsDifferenceBetweenBoardingAndArrival() {
        PassengerBoat boat = boatArrivingAt(4);

        boat.markBoarded(12);

        assertEquals(8, boat.getWaitingTime());
    }

    @Test
    void waitingTimeIsUnavailableBeforeBoarding() {
        PassengerBoat boat = boatArrivingAt(4);

        assertThrows(IllegalStateException.class, boat::getWaitingTime);
    }

    @Test
    void shipCannotBoardTwice() {
        PassengerBoat boat = boatArrivingAt(0);
        boat.markBoarded(3);

        assertThrows(IllegalStateException.class, () -> boat.markBoarded(4));
    }

    @Test
    void shipCannotBoardBeforeArrival() {
        PassengerBoat boat = boatArrivingAt(5);

        assertThrows(IllegalArgumentException.class, () -> boat.markBoarded(4));
    }

    @Test
    void shipCannotExitWithoutBoarding() {
        PassengerBoat boat = boatArrivingAt(0);

        assertThrows(IllegalStateException.class, () -> boat.markExited(5));
    }

    @Test
    void shipCannotExitBeforeItBoarded() {
        PassengerBoat boat = boatArrivingAt(0);
        boat.markBoarded(5);

        assertThrows(IllegalArgumentException.class, () -> boat.markExited(4));
    }

    @Test
    void shipCannotExitTwice() {
        PassengerBoat boat = boatArrivingAt(0);
        boat.markBoarded(5);
        boat.markExited(9);

        assertThrows(IllegalStateException.class, () -> boat.markExited(10));
    }

    @Test
    void descriptionContainsIdTypeAndDirection() {
        CargoShip ship = new CargoShip(3, Direction.DOWN, 0);

        assertEquals("#3 CARGO_SHIP (DOWN)", ship.getDescription());
    }

    @Test
    void constructorRejectsNegativeArrivalTick() {
        assertThrows(IllegalArgumentException.class, () -> new PassengerBoat(1, Direction.UP, -1));
    }

    @Test
    void constructorRejectsNullDirection() {
        assertThrows(NullPointerException.class, () -> new PassengerBoat(1, null, 0));
    }

    @Test
    void getExitedTickThrowsBeforeExit() {
        PassengerBoat boat = boatArrivingAt(0);
        assertThrows(IllegalStateException.class, boat::getExitedTick);

        boat.markBoarded(2);
        assertThrows(IllegalStateException.class, boat::getExitedTick);   // wsiadł, ale nie wypłynął
    }

    @Test
    void getExitedTickReturnsTickOfExit() {
        PassengerBoat boat = boatArrivingAt(0);
        boat.markBoarded(2);
        boat.markExited(5);

        assertEquals(5, boat.getExitedTick());
    }
}
