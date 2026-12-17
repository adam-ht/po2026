package agh.po.symulator;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class GearboxTest {
    private Gearbox gearbox;
    private static final double DELTA = 1e-9;

    @Before
    public void setUp() {
        double[] gearRatios = {0.39, 0.68};
        Clutch clutch = new Clutch("", "", 0, 0);
        gearbox = new Gearbox("ZF", "8HP", 0, 0, clutch, gearRatios);
    }

    @Test
    public void shiftUpWithoutClutch() {
        assertThrows(IllegalStateException.class, () -> gearbox.shiftUp());
        assertEquals(0, gearbox.getCurrentGear());
    }

    @Test
    public void shiftDownWithoutClutch() {
        gearbox.engageClutch();
        gearbox.shiftUp();
        gearbox.disengageClutch();
        assertThrows(IllegalStateException.class, () -> gearbox.shiftDown());
        assertEquals(1, gearbox.getCurrentGear());
    }

    @Test
    public void shiftUpChangesGears() {
        gearbox.engageClutch();
        gearbox.shiftUp();
        assertEquals(1, gearbox.getCurrentGear());
        assertEquals(0.39, gearbox.getCurrentGearRatio(), DELTA);
        gearbox.shiftUp();
        assertEquals(2, gearbox.getCurrentGear());
        assertEquals(0.68, gearbox.getCurrentGearRatio(), DELTA);
    }

    @Test
    public void shiftUpTopGearThrows() {
        gearbox.engageClutch();
        gearbox.shiftUp();
        gearbox.shiftUp();
        assertThrows(IllegalStateException.class, () -> gearbox.shiftUp());
    }

    @Test
    public void shiftDownThrows() {
        gearbox.engageClutch();
        assertThrows(IllegalStateException.class, () -> gearbox.shiftDown());
    }

    @Test
    public void shiftUpDownRatio() {
        gearbox.engageClutch();
        gearbox.shiftUp();
        assertEquals(1, gearbox.getCurrentGear());
        assertEquals(0.39, gearbox.getCurrentGearRatio(), DELTA);
        gearbox.shiftDown();
        assertEquals(0, gearbox.getCurrentGear());
        assertEquals(0, gearbox.getCurrentGearRatio(), DELTA);
    }

    @Test
    public void constructorEmptyTable() {
        Clutch clutch = new Clutch("", "", 0, 0);
        assertThrows(IllegalArgumentException.class, () -> new Gearbox("", "", 0, 0, clutch,  new double[0]));
    }
}