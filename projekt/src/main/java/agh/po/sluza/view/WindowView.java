package agh.po.sluza.view;

import agh.po.sluza.model.ship.Direction;
import agh.po.sluza.model.ship.Ship;
import agh.po.sluza.model.sim.SimulationSnapshot;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;

public class WindowView implements SimulationView {
    private static final int MAX_LOG_ENTRIES = 200;

    private final LockCanvas canvas;
    private final Label status = new Label();
    private final ListView<String> log = new ListView<>();
    private final BorderPane root = new BorderPane();

    public WindowView(double lowerLevel, double upperLevel, int chamberCapacity) {
        canvas = new LockCanvas(lowerLevel, upperLevel, chamberCapacity);
        Pane canvasPane = new Pane(canvas);
        canvasPane.setMinSize(0, 0);
        canvas.widthProperty().bind(canvasPane.widthProperty());
        canvas.heightProperty().bind(canvasPane.heightProperty());

        status.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        status.setPadding(new Insets(10));
        log.setPrefHeight(130);
        log.setFocusTraversable(false);
        root.setTop(status);
        root.setCenter(canvasPane);
        root.setBottom(new VBox(log));
    }

    public Parent getRoot() {
        return root;
    }

    public void setTickMillis(long tickMillis) {
        canvas.setTickMillis(tickMillis);
    }

    @Override
    public void render(SimulationSnapshot snapshot) {
        status.setText("Takt " + snapshot.tick() + "  |  " + Labels.describe(snapshot.phase())
                + "  |  kierunek: " + Labels.describe(snapshot.currentDirection()));
        canvas.draw(snapshot);
    }

    @Override
    public void showMessage(String text) {
        Platform.runLater(() -> addToLog(text));
    }

    // Zdarzenia przychodzą z wątku symulacji, a okno wolno zmieniać tylko w wątku JavaFX

    @Override
    public void onShipArrived(Ship ship, int tick) {
        Platform.runLater(() -> {
            canvas.shipArrived(ship);
            addToLog("[" + tick + "] przybywa " + describe(ship));
        });
    }

    @Override
    public void onShipBoarded(Ship ship, int tick) {
        Platform.runLater(() -> {
            canvas.shipBoarded(ship);
            addToLog("[" + tick + "] w komorze " + describe(ship));
        });
    }

    @Override
    public void onShipExited(Ship ship, int tick) {
        Platform.runLater(() -> {
            canvas.shipExited(ship);
            addToLog("[" + tick + "] odpływa " + describe(ship));
        });
    }

    @Override
    public void onCycleStarted(Direction direction, int tick) {
        Platform.runLater(() -> addToLog("[" + tick + "] nowy cykl, kierunek: " + Labels.describe(direction)));
    }

    private String describe(Ship ship) {
        return Labels.describe(ship.getType()) + " #" + ship.getId() + " (" + Labels.describe(ship.getDirection()) + ")";
    }

    private void addToLog(String text) {
        log.getItems().addFirst(text); // Najnowsze na górze
        if (log.getItems().size() > MAX_LOG_ENTRIES) {
            log.getItems().removeLast();
        }
    }
}
