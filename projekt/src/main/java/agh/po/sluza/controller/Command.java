package agh.po.sluza.controller;

public interface Command {
    String execute(SimulationController controller); // Zwraca komunikat dla operatora
}
