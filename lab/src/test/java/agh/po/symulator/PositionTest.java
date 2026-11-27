package agh.po.symulator;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class PositionTest {
    private Position position;
    private static final double DELTA = 1e-9;

    @Before
    public void setUp() {
        position = new Position(0, 0);
    }

    @Test
    public void distanceToReturnsVectorValue() {
        Position destination = new Position(3, 4);
        assertEquals(5, position.distanceTo(destination), DELTA);
    }

    @Test
    public void moveToMakesOneStepTowards() {
        Position destination = new Position(10, 0);
        position.moveTo(0.1, 10, destination);
        assertEquals(1, position.x, DELTA);
        assertEquals(0, position.y, DELTA);
    }

    @Test
    public void moveToMakesOneDiagonalStep(){
        Position destination = new Position(3, 4);
        position.moveTo(1, 1, destination);
        assertEquals(0.6, position.x, DELTA);
        assertEquals(0.8, position.y, DELTA);

    }

    @Test
    public void moveToExactDestination() {
        Position destination = new Position(1, 0);
        position.moveTo(1, 10, destination);
        assertEquals(1, position.x, DELTA);
        assertEquals(0, position.y, DELTA);
    }

    @Test
    public void moveToSamePosition() {
        position.moveTo(1, 0, new Position(0, 0));
        assertEquals(0, position.x, DELTA);
        assertEquals(0, position.y, DELTA);
    }

    @Test
    public void moveToNullDestinationThrows() {
        assertThrows(NullPointerException.class, () -> position.moveTo(0.1, 10, null));
    }

    @Test
    public void moveToNegativeDTThrows() {
        Position dest = new Position(1, 1);
        assertThrows(IllegalArgumentException.class, () -> position.moveTo(-0.1, 10, dest));
    }

    @Test
    public void moveToNegativeSpeedThrows() {
        Position dest = new Position(1, 1);
        assertThrows(IllegalArgumentException.class, () -> position.moveTo(0.1, -10, dest));
    }
}