package agh.po.symulator;


import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class EngineTest {
    private Engine engine;

    @Before
    public void setUp() {
        engine = new Engine("", "", "BJT", 10000);
    }

    @Test
    public void turnOnSetsIdleAndTurnOffResets() {
        assertEquals(0, engine.getRPM());
        engine.turnOn();
        assertEquals(800, engine.getRPM());
        engine.turnOff();
        assertEquals(0, engine.getRPM());
    }

    @Test
    public void increaseRPM() {
        assertEquals(0, engine.getRPM());
        engine.turnOn();
        assertEquals(800, engine.getRPM());
        engine.increaseRPM(1000);
        assertEquals(1800, engine.getRPM());
        engine.increaseRPM(20000);
        assertEquals(10000, engine.getRPM());
    }

    @Test
    public void decreaseRPM() {
        engine.turnOn();
        engine.increaseRPM(1000);
        engine.decreaseRPM(20000);
        assertEquals(800, engine.getRPM());
    }

    @Test
    public void increaseRPMThrows() {
        assertThrows(IllegalStateException.class, () -> engine.increaseRPM(20000));
    }

    @Test
    public void decreaseRPMThrows() {
        assertThrows(IllegalStateException.class, () -> engine.decreaseRPM(20000));
    }

    @Test
    public void increaseRPMNegative() {
        engine.turnOn();
        assertThrows(IllegalArgumentException.class, () -> engine.increaseRPM(-2000));
    }

    @Test
    public void decreaseRPMNegative() {
        engine.turnOn();
        assertThrows(IllegalArgumentException.class, () -> engine.decreaseRPM(-2000));
    }
}