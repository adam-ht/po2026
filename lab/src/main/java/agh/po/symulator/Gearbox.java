package agh.po.symulator;

public class Gearbox extends Component {
    int currentGear;
    int numberOfGears;
    Clutch clutch;
    double[] gearRatios;

    public Gearbox(String maker, String model, int weight, double price, Clutch clutch, double[] gearRatios) {
        super(maker, model, weight, price);
        if(gearRatios.length < 1) {
            throw new IllegalArgumentException("Number of gears cannot be less than 1");
        }
        this.numberOfGears = gearRatios.length;
        this.currentGear = 0;
        this.clutch = clutch;
        this.gearRatios = gearRatios;
    }

    public void shiftUp() {
        if (currentGear < numberOfGears) {
            if(clutch.isEngaged()){
                currentGear++;
            } else {
                throw new IllegalStateException("Clutch not engaged");
            }
        } else {
            throw new IllegalStateException("Cannot shift up");
        }
    }

    public int getNumberOfGears() {
        return numberOfGears;
    }

    public void shiftDown(){
        if (currentGear > 0) {
            if(clutch.isEngaged()){
                currentGear--;
            } else {
                throw new IllegalStateException("Clutch not engaged");
            }
        } else {
            throw new IllegalStateException("Cannot shift down");
        }
    }
    public void shiftNeutral() {
        currentGear = 0;
    }

    public int getCurrentGear() {
        return currentGear;
    }

    public double getCurrentGearRatio() {
        if(currentGear == 0){
            return 0;
        }
        return gearRatios[currentGear-1];
    }

    public void engageClutch() {
        clutch.engage();
    }

    public void disengageClutch() {
        clutch.disengage();
    }

    public boolean isEngaged() {return clutch.isEngaged();}

    public Clutch getClutch(){ return clutch; }
}
