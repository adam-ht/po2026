package agh.po.sluza.controller;

import agh.po.sluza.model.ship.Direction;
import agh.po.sluza.model.ship.ShipType;
import agh.po.sluza.model.sim.RandomArrivalGenerator;
import agh.po.sluza.stats.Statistics;
import agh.po.sluza.view.Labels;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.Locale;

public class ControlPanel extends VBox {
    private final SimulationController controller;
    private final RandomArrivalGenerator generator;
    private final Label statisticsLabel = new Label();

    public ControlPanel(SimulationController controller, RandomArrivalGenerator generator) {
        super(8);
        this.controller = controller;
        this.generator = generator;
        setPadding(new Insets(14));
        getChildren().addAll(
                header("Symulacja"), createPauseButtons(), createSpeedControl(),
                header("Dodaj statek"), createAddButtons(),
                header("Losowy ruch"), createTrafficControl(),
                header("Statystyki"), statisticsLabel);
        refresh();
    }

    public void refresh() {
        Statistics statistics = controller.getStatistics();
        statisticsLabel.setText(String.format(Locale.ROOT,
                "Przybyło: %d%nOpuściło śluzę: %d%nCykle: %d%nŚrednie czekanie: %.1f taktu%nNajdłuższe czekanie: %d",
                statistics.getArrivedCount(), statistics.getExitedCount(), statistics.getCycleCount(),
                statistics.getAverageWaitTime(), statistics.getMaxWaitTime()));
    }

    private Node createPauseButtons() {
        ToggleButton pause = new ToggleButton("Pauza");
        Button step = new Button("Jeden krok");
        step.setDisable(true);
        step.setOnAction(event -> controller.getSimulation().step());
        pause.setOnAction(event -> {
            boolean paused = pause.isSelected();
            controller.execute(paused ? new PauseCommand() : new ResumeCommand());
            pause.setText(paused ? "Wznów" : "Pauza");
            step.setDisable(!paused);
        });
        return stretch(new HBox(8, pause, step));
    }

    private Node createSpeedControl() {
        Label label = new Label();
        Slider slider = new Slider(1, 20, 1000.0 / controller.getRunner().getDelayMillis());
        Runnable update = () -> {
            controller.getRunner().setDelayMillis(Math.round(1000 / slider.getValue()));
            label.setText(String.format("Szybkość: %.0f taktów/s", slider.getValue()));
        };
        slider.valueProperty().addListener((observable, oldValue, newValue) -> update.run());
        update.run();
        return new VBox(4, label, slider);
    }

    private Node createAddButtons() {
        GridPane grid = new GridPane();
        grid.setHgap(6);
        grid.setVgap(6);
        for (ShipType type : ShipType.values()) {
            int row = type.ordinal();
            grid.add(new Label(Labels.describe(type)), 0, row);
            grid.add(createAddButton("↑", type, Direction.UP), 1, row);
            grid.add(createAddButton("↓", type, Direction.DOWN), 2, row);
        }
        Label hint = new Label("↑ w górę (z lewej), ↓ w dół (z prawej)");
        hint.setStyle("-fx-font-size: 11px; -fx-text-fill: #5b6b7a;");
        return new VBox(6, grid, hint);
    }

    private Button createAddButton(String text, ShipType type, Direction direction) {
        Button button = new Button(text);
        button.setMinWidth(42);
        // Bez komunikatu: przybycie statku i tak trafia do dziennika zdarzeń
        button.setOnAction(event -> new AddShipCommand(type, direction).execute(controller));
        return button;
    }

    private Node createTrafficControl() {
        Label label = new Label();
        Slider slider = new Slider(0, 15, generator.getArrivalProbability() * 100);
        Runnable update = () -> {
            generator.setArrivalProbability(slider.getValue() / 100);
            label.setText(String.format("Szansa na statek: %.0f%% na takt", slider.getValue()));
        };
        slider.valueProperty().addListener((observable, oldValue, newValue) -> update.run());
        update.run();
        return new VBox(4, label, slider);
    }

    private Label header(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");
        label.setPadding(new Insets(8, 0, 0, 0));
        return label;
    }

    private HBox stretch(HBox box) {
        for (Node node : box.getChildren()) {
            HBox.setHgrow(node, Priority.ALWAYS);
            ((Region) node).setMaxWidth(Double.MAX_VALUE);
        }
        return box;
    }
}
