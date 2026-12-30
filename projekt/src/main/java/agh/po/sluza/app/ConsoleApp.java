package agh.po.sluza.app;

import agh.po.sluza.controller.SimulationController;
import agh.po.sluza.view.ConsoleView;
import agh.po.sluza.view.SimulationView;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

class ConsoleApp {

    void run() throws IOException {
        SimulationView view = new ConsoleView(System.out);
        SimulationController controller = new SimulationSetup().createController(view);

        view.showMessage("Symulator śluzy wodnej");
        controller.processInput("help");
        controller.start();
        BufferedReader input = new BufferedReader(new InputStreamReader(System.in));
        while (controller.isRunning()) {
            String line = input.readLine();
            controller.processInput(line == null ? "quit" : line); // null = koniec wejścia
        }
        controller.processInput("stats");
    }
}
