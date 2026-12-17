package agh.po.symulatorgui;

import agh.po.symulator.*;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class AddCarController {
    public TextField makerTextField;
    public TextField modelTextField;
    public TextField plateTextField;
    public TextField topSpeedTextField;
    public ComboBox<EngineType> engineComboBox;
    public ComboBox<GearboxType> gearboxComboBox;
    public Button cancelButton;
    public Button confirmButton;
    private CarController mainController;


    public void setMainController(CarController main) { this.mainController = main; }
    private void close() { ((Stage) confirmButton.getScene().getWindow()).close(); }
    private void showError(String message) {
        new Alert(Alert.AlertType.ERROR, message).showAndWait();
    }

    @FXML
    private void initialize() {
        engineComboBox.getItems().addAll(EngineType.values());
        engineComboBox.getSelectionModel().selectFirst();
        gearboxComboBox.getItems().addAll(GearboxType.values());
        gearboxComboBox.getSelectionModel().selectFirst();
    }

    @FXML
    private void onCancelButton() {
        close();
    }

    @FXML
    private void onConfirmButton() {
        String maker = makerTextField.getText().trim();
        String model = modelTextField.getText().trim();
        String plate = plateTextField.getText().trim().toUpperCase();

        if (maker.isEmpty() || model.isEmpty() || plate.isEmpty()) {
            showError("Uzupełnij markę, model i numer rejestracyjny");
            return;
        }
        if (mainController.isPlateTaken(plate)) {
            showError("Samochód o numerze " + plate + " już jest na liście");
            return;
        }
        int topSpeed;
        try {
            topSpeed = Integer.parseInt(topSpeedTextField.getText().trim());
        } catch (NumberFormatException e) {
            showError("Vmax musi być liczbą całkowitą");
            return;
        }
        if (topSpeed <= 0) {
            showError("Vmax musi być większa od zera");
            return;
        }

        Car newCar = new Car(maker, model,
                engineComboBox.getValue().create(),
                gearboxComboBox.getValue().create(),
                plate, topSpeed);
        mainController.addCar(newCar);
        close();
    }

}
