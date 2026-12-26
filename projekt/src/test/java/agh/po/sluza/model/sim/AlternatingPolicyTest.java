package agh.po.sluza.model.sim;

import agh.po.sluza.model.ship.Direction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AlternatingPolicyTest {
    private DirectionPolicy policy;

    @BeforeEach
    void setUp() {
        policy = new AlternatingPolicy();
    }

    @Test
    void returnsEmptyWhenBothQueuesAreEmpty() {
        assertTrue(policy.chooseNext(0, 0, Direction.UP).isEmpty());
    }

    @Test
    void switchesToOppositeDirectionWhenItHasShips() {
        assertEquals(Direction.DOWN, policy.chooseNext(3, 1, Direction.UP).get());
    }

    @Test
    void repeatsSameDirectionWhenOppositeQueueIsEmpty() {
        assertEquals(Direction.UP, policy.chooseNext(3,0,Direction.UP).get());
    }

    @Test
    void switchesFromDownToUpWhenUpHasShips() {
        assertEquals(Direction.UP, policy.chooseNext(2,3,Direction.DOWN).get());
    }

    @Test
    void repeatsDownWhenUpQueueIsEmpty() {
        assertEquals(Direction.DOWN, policy.chooseNext(0,2,Direction.DOWN).get());
    }

    @Test
    void choosesOppositeWhenOnlyOppositeHasShips() {
        assertEquals(Direction.DOWN, policy.chooseNext(0,2, Direction.UP).get());
    }

    @Test
    void firstCycleChoosesUpWhenOnlyUpHasShips() {
        assertEquals(Direction.UP, policy.chooseNext(2,0,null).get());
    }

    @Test
    void firstCycleChoosesDownWhenOnlyUpHasShips() {
        assertEquals(Direction.DOWN, policy.chooseNext(0,2,null).get());
    }

    @Test
    void firstCycleChoosesUPWhenBothHaveShips() {
        assertEquals(Direction.UP, policy.chooseNext(2,2,null).get());
    }

    @Test
    void rejectsNegativeQueueSizes() {
        assertThrows(IllegalArgumentException.class, ()-> policy.chooseNext(-1, 0, Direction.UP).get());
        assertThrows(IllegalArgumentException.class, ()-> policy.chooseNext(0, -1, Direction.UP).get());
    }
}
