package agh.po.sluza.controller;

public class PauseCommand implements Command {
    @Override
    public String execute(SimulationController controller) {
        controller.getRunner().pause();
        return "Symulacja wstrzymana.";
    }
}
