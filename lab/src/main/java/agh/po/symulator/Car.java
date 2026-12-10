package agh.po.symulator;

import com.sun.javafx.scene.layout.ScaledMath;

import static com.sun.javafx.scene.layout.ScaledMath.round;

public class Car {
    Engine engine;
    Gearbox gearbox;
    String maker;
    String model;
    String licensePlate;
    int topSpeed;
    Position position;
    private static final double A = 0.01;
    private static final double DT = 0.1;

    public Car(String maker, String model, Engine engine, Gearbox gearbox, String licensePlate, int topSpeed){
        this.engine = engine;
        this.gearbox = gearbox;
        this.topSpeed = topSpeed;
        this.position = new Position(1,1);
        this.licensePlate = licensePlate;
        this.maker = maker;
        this.model = model;
    }

    @Override
    public String toString() {
        return maker + " " + model + " (" + licensePlate + ")";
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
    }

    public void turnOff(){
        engine.turnOff();
        gearbox.shiftNeutral();
    }

    public double getCurrentSpeed() {
        if (gearbox.getClutch().isEngaged()) {
            return 0.0;
        }
        double scaled = ScaledMath.rint(A * engine.getRPM() * gearbox.getCurrentGearRatio(), 2);
        if (scaled > topSpeed) {
            return topSpeed;
        }
        return scaled;
    }

    public void driveTo(Position target){
        if(getCurrentSpeed() == 0){
            throw new IllegalStateException("Car cannot move: engine off or neutral");
        }
        while(position.distanceTo(target) > 0){
            position.moveTo(DT, getCurrentSpeed(), target);
        }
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

    public static void main(String[] args){
        Engine engine1 = new Engine("", "", 6000);
        Clutch clutch1 = new Clutch("", "");
        double[] gearRatios = {0.39, 0.68, 0.96, 1.15, 1.28, 1.36, 1.49, 1.62};
        Gearbox gearbox1 = new Gearbox("ZF", "8HP", clutch1, gearRatios);

        Car car = new Car("Seat", "Ibiza", engine1, gearbox1, "SWD07527", 200);
        car.turnOn();
        car.engine.increaseRPM(2220);
        car.gearbox.engageClutch();
        car.gearbox.shiftUp();
        car.gearbox.shiftUp();
        car.gearbox.disengageClutch();
        car.driveTo(new Position(1, 5));
        car.printInfo();

        car.turnOff();
        car.printInfo();
    }
}
