package agh.po.symulatorgui;

import agh.po.symulator.*;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Arc;
import javafx.scene.shape.Circle;
import javafx.util.Duration;

public class CarController implements CarListener {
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
    public Accordion detailsAccordion;
    public TitledPane carPane;
    public CheckMenuItem darkModeMenuItem;
    public BorderPane rootPane;
    public Button goToButton;
    private Car car;
    private Position pos;
    private final PauseTransition statusTimer = new PauseTransition(Duration.seconds(3));
    private final String darkCss = getClass().getResource("dark.css").toExternalForm();



    Engine vwEngine = new Engine("VW", "BXW", 0, 0, 6200);
    Engine bmwEngine = new Engine("BMW", "B58", 0, 0, 7200);
    Engine subaruEngine = new Engine("Subaru", "FB25", 0, 0, 6700);
    Engine mazdaEngine = new Engine("Mazda", "13B-REW", 0, 0, 8000);
    Clutch clutch = new Clutch("Sachs", "Performance", 0, 0);
    Clutch clutch2 = new Clutch("Sachs", "Performance", 0, 0);
    Clutch clutch3 = new Clutch("Sachs", "Performance", 0, 0);
    Clutch clutch4 = new Clutch("Sachs", "Performance", 0, 0);
    double[] eightSP = {0.67, 0.84, 1, 1.29, 1.67, 2.11, 3.14, 4.71};
    double[] fiveSP = {1, 1.24, 1.67, 2.49, 4.21};
    double[] sixSP = {0.851, 1, 1.234, 1.665, 2.496, 4.35};
    Gearbox bmwGB = new Gearbox("ZF", "8HP", 0, 0, clutch, eightSP);
    Gearbox vwGB = new Gearbox("ZF", "S5", 0, 0, clutch2, fiveSP);
    Gearbox mazdaGB = new Gearbox("ZF", "S5", 0, 0, clutch3, fiveSP);
    Gearbox subaruGB = new Gearbox("ZF", "6HP", 0, 0, clutch4, sixSP);

    @Override
    public void update(){
        Platform.runLater(() -> refresh());
    }

    private void setActive(Car newCar) {
        if (car != null) car.removeListener(this);
        car = newCar;
        if (car != null) car.addListener(this);
        refresh();
    }

    private void showComponent (Component c, Label makerLabel, Label modelLabel) {
        makerLabel.setText(c.getMaker());
        modelLabel.setText(c.getModel());
    }

    private void clearLabels(Label... labels) {
        for (Label l : labels) l.setText("—");
    }

    @FXML
    private void initialize() {
        cars.add(new Car("Seat", "Ibiza", vwEngine, vwGB, "SWD07527", 186));
        cars.add(new Car("BMW", "M4", bmwEngine, bmwGB, "WW55910", 260));
        cars.add(new Car("Mazda", "Cosmo", mazdaEngine, mazdaGB, "SWD52612", 185));
        cars.add(new Car("Subaru", "Forester", subaruEngine, subaruGB, "SR55652", 212));
        carComboBox.setItems(cars);
        carComboBox.setOnAction(event -> {
            setActive(carComboBox.getSelectionModel().getSelectedItem());
        });
        carComboBox.getSelectionModel().selectFirst();
        setActive(carComboBox.getSelectionModel().getSelectedItem());
        detailsAccordion.setExpandedPane(carPane);
        darkModeMenuItem.setSelected(false);
        onDarkModeMenuItem();
        mapPane.setOnMouseClicked(event -> {
            pos = new Position(event.getX(), event.getY());
            targetMarker.setCenterX(event.getX());
            targetMarker.setCenterY(event.getY());
            targetMarker.setVisible(true);
        });
    }

    @FXML
    private void onDarkModeMenuItem(){
        if (darkModeMenuItem.isSelected()) {
            rootPane.getStylesheets().add(darkCss);
        } else {
            rootPane.getStylesheets().remove(darkCss);
        }
    }

    @FXML
    private void onStartButton() {
        car.turnOn();
    }

    @FXML
    private void onStopButton() {
        car.turnOff();
    }

    @FXML
    private void onGasUpButton() {
        try{
            car.increaseRPM(100);
        } catch (Exception e) {
            showException(e.getMessage());
        }
    }

    @FXML
    private void onGasDownButton() {
        try {
            car.decreaseRPM(100);
        } catch (Exception e) {
            showException(e.getMessage());
        }
    }

    @FXML
    private void onGearUpButton() {
        try {
            car.shiftUp();

        } catch (Exception e) {
            showException(e.getMessage());
        }
    }

    @FXML
    private void onRemoveCarButton() {
        if(car == null) return;
        cars.remove(car);
        if(cars.isEmpty()) {
            setActive(null);
        } else {
            carComboBox.getSelectionModel().selectFirst();
            setActive(carComboBox.getSelectionModel().getSelectedItem());
        }
    }

    @FXML
    private void onGearDownButton() {
        try {
            car.shiftDown();

        } catch (Exception e) {
            showException(e.getMessage());
        }
    }

    @FXML
    private void onClutchButton() {
        if(clutchButton.isSelected()){
            car.engageClutch();
        }else{
            car.disengageClutch();
        }
    }

    @FXML
    private void onGoTo() {
        if(pos == null){
            showException("Kliknij na mapie, żeby wybrać cel");
            return;
        }
        if(car.getGearbox().isEngaged()){
            showException("Puść sprzęgło");
            return;
        }
        try{
            car.driveTo(pos,10);
        } catch (Exception e) {
            showException(e.getMessage());
        }
    }

    private void showException(String message) {
        statusLabel.setText(message);
        statusLabel.setStyle("-fx-background-color: #fcebeb; -fx-text-fill: #a32d2d");
        statusTimer.setOnFinished(e -> {
            statusLabel.setText("");
            statusLabel.setStyle("");
        });
        statusTimer.playFromStart();

//        Alert alert = new Alert(Alert.AlertType.ERROR);
//        alert.setTitle("Błąd");
//        alert.setHeaderText(null);
//        alert.setContentText(message);
//        alert.getDialogPane().getStylesheets().add(getClass().getResource("dark.css").toExternalForm());
//        alert.showAndWait();
    }


    private void refresh() {
        boolean noCar = (car == null);
        for (ButtonBase b : new ButtonBase[]{startButton, stopButton, gasUpButton, gasDownButton,
                gearUpButton, gearDownButton, clutchButton, removeCarButton, goToButton}) {
            b.setDisable(noCar);
        }
        if (noCar) {
            clearLabels(carMakerLabel, carModelLabel, carPlateLabel, carTopSpeedLabel,
                    engineMakerLabel, engineModelLabel, engineMaxRpmLabel, engineIdleRpmLabel,
                    gearboxMakerLabel, gearboxModelLabel, gearboxGearsLabel,
                    clutchMakerLabel, clutchModelLabel, engineLabel, clutchLabel,
                    gearLabel, rpmLabel, speedLabel);
            rpmArc.setLength(0);
            return;
        }

        carImage.setVisible(true);
        if (car.getEngine().isOn()) {
            engineLabel.setText("silnik ON");
        } else {
            engineLabel.setText("silnik OFF");
        }

        clutchButton.setSelected(car.getGearbox().isEngaged());
        if(car.getGearbox().isEngaged())
            clutchLabel.setText("sprzęgło wciśnięte");
        else
            clutchLabel.setText("sprzęgło zwolnione");

        if(car.getGearbox().getCurrentGear() == 0){
            gearLabel.setText("N");
        }else{
            gearLabel.setText("" + car.getGearbox().getCurrentGear());
        }

        rpmLabel.setText("" + car.getEngine().getRPM());
        double len = 270.0 * car.getEngine().getRPM() / car.getEngine().maxRPM;
        rpmArc.setStartAngle(225 - len);
        rpmArc.setLength(len);

        speedLabel.setText(String.format("%.1f", car.getCurrentSpeed()));

        carMakerLabel.setText(car.getMaker());
        carModelLabel.setText(car.getModel());
        carPlateLabel.setText(car.getLicensePlate());
        carTopSpeedLabel.setText("" + car.getTopSpeed());
        engineIdleRpmLabel.setText("" + car.getEngine().idleRPM);
        engineMaxRpmLabel.setText("" + car.getEngine().maxRPM);
        showComponent(car.getEngine(), engineMakerLabel, engineModelLabel);
        showComponent(car.getGearbox(), gearboxMakerLabel, gearboxModelLabel);
        gearboxGearsLabel.setText("" + car.getGearbox().getNumberOfGears());
        showComponent(car.getGearbox().getClutch(), clutchMakerLabel, clutchModelLabel);

        carImage.setTranslateX(car.getPosition().getX());
        carImage.setTranslateY(car.getPosition().getY());
    }
}
