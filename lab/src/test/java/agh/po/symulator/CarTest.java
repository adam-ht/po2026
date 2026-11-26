package agh.po.symulator;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class CarTest {
    Engine engine = new Engine("VW", "1.4", "BJT", 5000);
    Clutch clutch = new Clutch("", "");
    Gearbox gearbox = new Gearbox("Vw", "Manual", 5, clutch);
    Car car = new Car("Seat", "Ibiza", engine, gearbox, "SWD07527", 180);

    @Test
    public void testCarCreation(){
        assertNotNull(car);
    }

    @Test
    public void testIncreseRPM(){
        assertEquals(0, car.engine.getRPM());
        car.engine.turnOn();
        assertEquals(800, car.engine.getRPM());
    }
}
