package agh.po.symulator;

public class Gearbox extends Component {
    int currentGear;
    int numberOfGears;
    Clutch clutch;
    double[] gearRatios = {0.5, 1.0, 1.5, 2.0, 2.5};

    public Gearbox(String maker, String model, int numberOfGears, Clutch clutch) {
        super(maker, model);
        this.numberOfGears = numberOfGears;
        this.currentGear = 0;
        this.clutch = clutch;
    }

    void shiftUp() {
        if (currentGear < numberOfGears && clutch.isEngaged()) {
            currentGear++;
        }
    }

    void shiftDown(){
        if (currentGear > 0 && clutch.isEngaged()) {
            currentGear--;
        }
    }
    void shiftNeutral() {
        currentGear = 0;
    }

    public int getCurrentGear() {
        return currentGear;
    }

    public double getCurrentGearRatio() {
        return gearRatios[currentGear];
    }

    public void engageClutch() {
        clutch.engage();
    }

    public void disengageClutch() {
        clutch.disengage();
    }
}
