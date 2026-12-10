package agh.po.symulatorgui;

import agh.po.symulator.Car;
import agh.po.symulator.Clutch;
import agh.po.symulator.Engine;
import agh.po.symulator.Gearbox;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Arc;
import javafx.scene.shape.Circle;

public class CarController {
    private final ObservableList<Car> cars = FXCollections.observableArrayList();
    public MenuItem closeMenuItem;
    public MenuItem removeCarMenuItem;
    public MenuItem aboutMenuItem;
    public Button addCarButton;
    public Button removeCarButton;
    public ComboBox<Car> carComboBox;
    public Label carMakerLabel;
    public Label carModelLabel;
    public Label carPlateLabel;
    public Label carTopSpeedLabel;
    public Label engineMakerLabel;
    public Label engineModelLabel;
    public Label engineMaxRpmLabel;
    public Label engineIdleRpmLabel;
    public Label gearboxMakerLabel;
    public Label gearboxModelLabel;
    public Label gearboxGearsLabel;
    public Label clutchMakerLabel;
    public Label clutchModelLabel;
    public Circle targetMarker;
    public Pane mapPane;
    public Arc rpmArc;
    public Label rpmLabel;
    public Label speedLabel;
    public Label gearLabel;
    public Button startButton;
    public Label engineLabel;
    public Label clutchLabel;
    public Button gasUpButton;
    public Button stopButton;
    public Button gasDownButton;
    public Button gearUpButton;
    public Button gearDownButton;
    public ToggleButton clutchButton;
    public Label statusLabel;
    public ImageView carImage;
    private Car car;

    Engine engine1 = new Engine("", "", "BXW", 6000);
    Clutch clutch1 = new Clutch("", "");
    double[] gearRatios = {0.39, 0.68, 0.96, 1.15, 1.28, 1.36, 1.49, 1.62};
    Gearbox gearbox1 = new Gearbox("ZF", "8HP", clutch1, gearRatios);

    @FXML
    public void initialize() {
        cars.add(new Car("Seat", "Ibiza", engine1, gearbox1, "SWD07527", 200));
        cars.add(new Car("Ford", "Focus", engine1, gearbox1, "WW55910", 200));
        cars.add(new Car("Ford", "Mondeo", engine1, gearbox1, "SWD52612", 200));
        carComboBox.setItems(cars);
        carComboBox.setOnAction(event -> {
            car = carComboBox.getSelectionModel().getSelectedItem();
            refresh();
        });
        carImage.setTranslateX(0);
        carImage.setTranslateY(0);
        refresh();
    }

    @FXML
    private void onStartButton() {
        car.turnOn();
        System.out.println("Car started");
        refresh();
    }

    @FXML
    private void onStopButton() {
        car.turnOff();
        System.out.println("Car stopped");
        refresh();
    }

    @FXML
    private void onGasUpButton() {
        engine1.increaseRPM(100);
        System.out.println("Obroty " + engine1.getRPM());
        refresh();
    }

    @FXML
    private void onGasDownButton() {
        engine1.decreaseRPM(100);
        System.out.println("Obroty " + engine1.getRPM());
        refresh();
    }

    @FXML
    private void onGearUpButton() {
        try {
            car.getGearbox().shiftUp();

        } catch (Exception e) {
            showException(e.getMessage());
        }
        refresh();
    }

    @FXML
    private void setRemoveCarButton() {
        cars.remove(car);
        refresh();
    }

    @FXML
    private void onGearDownButton() {
        try {
            car.getGearbox().shiftDown();

        } catch (Exception e) {
            showException(e.getMessage());
        }
        refresh();
    }

    @FXML
    private void onClutchButton() {
        if(clutchButton.isSelected()){
            car.getGearbox().engageClutch();
        }else{
            car.getGearbox().disengageClutch();
        }
        refresh();
    }

    private void showException(String wiadomosc) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Błąd");
        alert.setHeaderText(null);
        alert.setContentText(wiadomosc);
        alert.showAndWait();
    }


    private void refresh() {
        if(car == null){
            engineLabel.setText("-");
            clutchLabel.setText("-");
            gearLabel.setText("-");
            rpmLabel.setText("-");
            speedLabel.setText("-");
            carMakerLabel.setText("-");
            carModelLabel.setText("-");
            return;
        }
        if (engine1.getRPM() >= 800) {
            engineLabel.setText("car ON");
        } else {
            engineLabel.setText("car OFF");
        }
        if(clutch1.isEngaged())
            clutchLabel.setText("sprzęgło wciśnięte");
        else
            clutchLabel.setText("sprzęgło wyłączone");

        if(gearbox1.getCurrentGear() == 0){
            gearLabel.setText("N");
        }else{
            gearLabel.setText("" + gearbox1.getCurrentGear());
        }

        rpmLabel.setText("" + engine1.getRPM());
        double len = 270.0 * engine1.getRPM() / engine1.maxRPM;
        rpmArc.setStartAngle(225 - len);
        rpmArc.setLength(len);

        speedLabel.setText("" + car.getCurrentSpeed());

        carMakerLabel.setText(car.getMaker());
        carModelLabel.setText(car.getModel());
        carPlateLabel.setText(car.getLicensePlate());
        carTopSpeedLabel.setText("" + car.getTopSpeed());
        engineIdleRpmLabel.setText("" + engine1.idleRPM);
        engineMaxRpmLabel.setText("" + engine1.maxRPM);
        engineMakerLabel.setText(engine1.getMaker());
        engineModelLabel.setText(engine1.getModel());
        gearboxMakerLabel.setText(gearbox1.getMaker());
        gearboxModelLabel.setText(gearbox1.getModel());
        gearboxGearsLabel.setText("" + gearbox1.getNumberOfGears());
        clutchMakerLabel.setText(clutch1.getMaker());
        clutchModelLabel.setText(clutch1.getModel());
    }
}
