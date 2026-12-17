package agh.po.symulator;

public class Engine extends Component {
    public int maxRPM;
    int currentRPM;
    public final int idleRPM = 800;
    boolean isOn;

    public Engine(String maker, String model, int weight, double price, int maxRPM){
        super(maker, model, weight, price);
        this.maxRPM = maxRPM;
    }

    public boolean isOn() {
        return isOn;
    }

    public void turnOn(){
        if(isOn){
            throw new IllegalStateException("Silnik już włączony, czy chcesz zapłacić za nowy rozrusznik?");
        }
        currentRPM = idleRPM;
        isOn = true;
    }

    public void turnOff(){
        currentRPM = 0;
        isOn = false;
    }

    public void increaseRPM(int rpm){
        if(isOn){
            if(rpm < 0){
                throw new IllegalArgumentException("RPM cannot be negative");
            }
            if(currentRPM + rpm <= maxRPM){
                currentRPM += rpm;
            } else {
                currentRPM = maxRPM;
            }
        } else {
            throw new IllegalStateException("Engine is off");
        }
    }

    public void decreaseRPM(int rpm){
        if(isOn){
            if(rpm < 0){
                throw new IllegalArgumentException("RPM cannot be negative");
            }
            if(currentRPM - rpm >= idleRPM){
                currentRPM -= rpm;
            } else {
                currentRPM = idleRPM;
            }
        } else {
            throw new IllegalStateException("Engine is off");
        }
    }

    public int getRPM(){
        return currentRPM;
    }
}
