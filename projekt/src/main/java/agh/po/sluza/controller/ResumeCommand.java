package agh.po.sluza.controller;

public class ResumeCommand implements Command {
    @Override
    public String execute(SimulationController controller) {
        controller.getRunner().resume();
        return "Symulacja działa.";
    }
}
