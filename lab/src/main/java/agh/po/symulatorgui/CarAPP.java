package agh.po.symulatorgui;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class CarAPP extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new
                FXMLLoader(getClass().getResource("car-GUI.fxml"));
        stage.setTitle("Symulator samochodu");
        stage.setScene(new Scene(loader.load(), 1000, 600));
        stage.show();
    }
    public static void main(String[] args) { launch(args); }
}
