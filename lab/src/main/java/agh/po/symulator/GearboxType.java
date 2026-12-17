package agh.po.symulator;

public enum GearboxType {
    MANUAL_5("ZF", "S5",  new double[]{1, 1.24, 1.67, 2.49, 4.21}),
    MANUAL_6("ZF", "6HP", new double[]{0.851, 1, 1.234, 1.665, 2.496, 4.35});

    private final String maker, model;
    private final double[] ratios;

    GearboxType(String maker, String model, double[] ratios) {
        this.maker = maker; this.model = model; this.ratios = ratios;
    }

    public Gearbox create() {
        return new Gearbox(maker, model, 50, 1500, new Clutch("Sachs", "Standard", 6, 600.0), ratios);
    }

    @Override public String toString() { return model + " (" + ratios.length + " biegów)"; }
}
