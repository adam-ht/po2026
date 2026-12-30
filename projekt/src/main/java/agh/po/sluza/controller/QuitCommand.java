package agh.po.sluza.controller;

public class QuitCommand implements Command {
    @Override
    public String execute(SimulationController controller) {
        controller.stop();
        return "Symulacja zakończona.";
    }
}
