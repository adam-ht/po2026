package agh.po.sluza.model.lock;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GateTest {
    private Gate gate;

    @BeforeEach
    void setUp() {
        gate = new Gate(GateSide.LOWER, 2);
    }

    private void openFully() {
        gate.startOpening();
        gate.advance();
        gate.advance();
    }

    @Test
    void startClosingThrowsWhenGateIsClosed() {
        assertThrows(IllegalStateException.class, gate::startClosing);
    }

    @Test
    void startClosingThrowsWhileGateIsOpening() {
        gate.startOpening();

        assertThrows(IllegalStateException.class, gate::startClosing);
    }

    @Test
    void startClosingThrowsWhileGateIsClosing() {
        openFully();
        gate.startClosing();

        assertThrows(IllegalStateException.class, gate::startClosing);
    }

    @Test
    void startOpeningThrowsWhileGateIsOpening() {
        gate.startOpening();

        assertThrows(IllegalStateException.class, gate::startOpening);
    }

    @Test
    void startOpeningThrowsWhileGateIsClosing() {
        openFully();
        gate.startClosing();

        assertThrows(IllegalStateException.class, gate::startOpening);
    }

    @Test
    void closingPassesThroughClosingStateBeforeClosed() {
        openFully();

        gate.startClosing();
        assertEquals(GateState.CLOSING, gate.getState());

        gate.advance();
        assertEquals(GateState.CLOSING, gate.getState());

        gate.advance();
        assertEquals(GateState.CLOSED, gate.getState());
        assertTrue(gate.isClosed());
    }

    @Test
    void advanceDoesNothingWhenGateIsNotMoving() {
        gate.advance();
        assertEquals(GateState.CLOSED, gate.getState());

        openFully();
        gate.advance();
        assertEquals(GateState.OPEN, gate.getState());
    }

    @Test
    void oneTickGateOpensInSingleAdvance() {
        Gate fastGate = new Gate(GateSide.UPPER, 1);

        fastGate.startOpening();
        fastGate.advance();

        assertEquals(GateState.OPEN, fastGate.getState());
    }

    @Test
    void gateCanBeOpenedAndClosedRepeatedly() {
        openFully();
        gate.startClosing();
        gate.advance();
        gate.advance();

        openFully();

        assertTrue(gate.isOpen());
    }
}