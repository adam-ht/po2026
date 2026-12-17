package agh.po.symulator;

import java.util.ArrayList;
import java.util.List;

public class Car extends Thread {
    Engine engine;
    Gearbox gearbox;
    String maker;
    String model;
    String licensePlate;
    int topSpeed;
    Position position;
    private static final double A = 0.01;
    private static final double DT = 0.1;
    private final List<CarListener> listeners = new ArrayList<>();
    private volatile Position destination;

    public Car(String maker, String model, Engine engine, Gearbox gearbox, String licensePlate, int topSpeed){
        this.engine = engine;
        this.gearbox = gearbox;
        this.topSpeed = topSpeed;
        this.position = new Position(1,1);
        this.licensePlate = licensePlate;
        this.maker = maker;
        this.model = model;
        setDaemon(true);
        start();
    }

    @Override
    public String toString() {
        return maker + " " + model + " (" + licensePlate + ")";
    }

    @Override
    public void run() {
        double dt = 0.1;
        while (true) {
            Position docelowa = destination;
            if (docelowa != null && !position.matches(docelowa)) {
                position.moveTo(dt, getCurrentSpeed(), docelowa);
                notifyListeners();
            }
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                return;
            }
        }
    }

    public Position getPosition() {
        return position;
    }

    public Engine getEngine(){
        return engine;
    }

    public Gearbox getGearbox(){
        return gearbox;
    }


    public String getMaker(){
        return maker;
    }

    public String getModel(){
        return model;
    }

    public String getLicensePlate(){
        return licensePlate;
    }

    public int getTopSpeed() {
        return topSpeed;
    }

    public void turnOn(){
        engine.turnOn();
        notifyListeners();
    }

    public void turnOff(){
        engine.turnOff();
        gearbox.shiftNeutral();
        notifyListeners();
    }

    public void increaseRPM(int rpm) { engine.increaseRPM(rpm); notifyListeners(); }
    public void decreaseRPM(int rpm) { engine.decreaseRPM(rpm); notifyListeners(); }
    public void shiftUp() { gearbox.shiftUp(); notifyListeners(); }
    public void shiftDown() { gearbox.shiftDown(); notifyListeners(); }
    public void engageClutch() {
        gearbox.engageClutch();
        notifyListeners();
    }

    public void disengageClutch() {
        gearbox.disengageClutch();
        notifyListeners();
    }



    public double getCurrentSpeed() {
        if (gearbox.getClutch().isEngaged()) {
            return 0.0;
        }
        double scaled = A * engine.getRPM() * gearbox.getCurrentGearRatio();;
        if (scaled > topSpeed) {
            return topSpeed;
        }
        return scaled;
    }

    public void driveTo(Position target, int steps){
        this.destination = target;
        if(getCurrentSpeed() == 0){
            throw new IllegalStateException("Car cannot move: engine off or neutral");
        }
//        while(position.distanceTo(target) > 0){
//            position.moveTo(DT, getCurrentSpeed(), target);
//        }
        for(int i=0; i< steps && position.distanceTo(target) > 0; i++) {
            position.moveTo(DT, getCurrentSpeed(), target);
        }
        notifyListeners();
    }

    public int getWeight() {
        return engine.getWeight() + gearbox.getWeight() + gearbox.getClutch().getWeight();
    }


    public void printInfo(){
        System.out.println("Is on: " + engine.isOn);
        System.out.println("Maker: " + maker);
        System.out.println("Model: " + model);
        System.out.println("License Plate: " + licensePlate);
        System.out.println("Current position: " + position.getPos());
        System.out.println("Current gear: " + gearbox.getCurrentGear());
        System.out.println("Current gear ratio: " + gearbox.getCurrentGearRatio());
        System.out.println("Clutch pressed: " + gearbox.clutch.isEngaged());
        System.out.println("Engine RPM: " + engine.getRPM());

    }

    public void addListener(CarListener l) { listeners.add(l); }
    public void removeListener(CarListener l)
    { listeners.remove(l); }
    private void notifyListeners() {
        for (CarListener l : listeners) {
            l.update();
        }
    }

    public static void main(String[] args){
        Engine engine1 = new Engine("", "", 0, 0, 6000);
        Clutch clutch1 = new Clutch("", "", 0, 0);
        double[] gearRatios = {0.39, 0.68, 0.96, 1.15, 1.28, 1.36, 1.49, 1.62};
        Gearbox gearbox1 = new Gearbox("ZF", "8HP", 0, 0, clutch1, gearRatios);

        Car car = new Car("Seat", "Ibiza", engine1, gearbox1, "SWD07527", 200);
        car.turnOn();
        car.engine.increaseRPM(2220);
        car.gearbox.engageClutch();
        car.gearbox.shiftUp();
        car.gearbox.shiftUp();
        car.gearbox.disengageClutch();
//        car.driveTo(new Position(1, 5), 5);
        car.printInfo();

        car.turnOff();
        car.printInfo();
    }
}
