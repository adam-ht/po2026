package agh.po.symulator;

public class Component {
    String maker;
    String model;
    int weight;
    double price;

    public Component(String maker, String model, int weight, double price) {
        this.maker = maker;
        this.model = model;
        this.weight = weight;
        this.price = price;
    }

    public String getMaker() {
        return maker;
    }

    public String getModel() {
        return model;
    }

    public int getWeight() {
        return weight;
    }

    public double getPrice() {
        return price;
    }
}
