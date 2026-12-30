package agh.po.sluza.controller;

public class HelpCommand implements Command {
    @Override
    public String execute(SimulationController controller) {
        return String.join(System.lineSeparator(),
                "Polecenia:",
                "  Enter                              pokaż stan śluzy",
                "  add up|down passenger|cargo|barge  dodaj statek",
                "  pause / resume                     wstrzymaj / wznów symulację",
                "  stats                              pokaż statystyki",
                "  help                               pokaż polecenia",
                "  quit                               zakończ symulację");
    }
}
