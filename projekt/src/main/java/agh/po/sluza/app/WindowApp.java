package agh.po.sluza.app;

import agh.po.sluza.controller.ControlPanel;
import agh.po.sluza.controller.SimulationController;
import agh.po.sluza.view.WindowView;
import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

public class WindowApp extends Application {
    private SimulationController controller;

    @Override
    public void start(Stage stage) {
        SimulationSetup setup = new SimulationSetup();
        WindowView view = new WindowView(SimulationSetup.LOWER_LEVEL, SimulationSetup.UPPER_LEVEL, SimulationSetup.CHAMBER_CAPACITY);
        controller = setup.createController(view);
        ControlPanel panel = new ControlPanel(controller, setup.getGenerator());
        ScrollPane panelScroll = new ScrollPane(panel);
        panelScroll.setFitToWidth(true);
        panelScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        panelScroll.setMinWidth(265);

        BorderPane root = new BorderPane(view.getRoot());
        root.setLeft(panelScroll);
        stage.setTitle("Symulator śluzy wodnej");
        stage.setScene(new Scene(root, 1240, 720));
        stage.setMinWidth(800);
        stage.setMinHeight(500);
        stage.show();

        controller.start();
        new AnimationTimer() {
            @Override
            public void handle(long now) {
                view.setTickMillis(controller.getRunner().getDelayMillis());
                view.render(controller.getSimulation().getSnapshot());
                panel.refresh();
            }
        }.start();
    }

    @Override
    public void stop() {
        controller.stop();
    }
}
