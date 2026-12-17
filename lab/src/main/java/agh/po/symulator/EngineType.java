package agh.po.symulator;

public enum EngineType {
    GASOLINE("", "Benzynowy 1.6", 120, 6000, 6500),
    DIESEL("", "Diesel 2.0 TDI", 165, 9500, 4500);
    private final String maker;
    private final String model;
    private final int weight;
    private final double price;
    private final int maxRPM;
    EngineType(String maker, String model, int weight, double price, int maxRPM) {
        this.maker = maker;
        this.model = model;
        this.weight = weight;
        this.price = price;
        this.maxRPM = maxRPM;
    }
    public Engine create() { return new Engine(maker, model, weight, price, maxRPM); }
    @Override public String toString() { return model; }
}
