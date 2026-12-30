package agh.po.sluza.controller;

import agh.po.sluza.stats.Statistics;

import java.util.Locale;

public class ShowStatsCommand implements Command {
    @Override
    public String execute(SimulationController controller) {
        Statistics statistics = controller.getStatistics();
        return String.join(System.lineSeparator(),
                "=== Statystyki ===",
                "  Przybyło: " + statistics.getArrivedCount(),
                "  Wpłynęło do komory: " + statistics.getBoardedCount(),
                "  Opuściło śluzę: " + statistics.getExitedCount(),
                "  Cykle: " + statistics.getCycleCount(),
                String.format(Locale.ROOT, "  Średni czas oczekiwania: %.1f", statistics.getAverageWaitTime()),
                "  Maks. czas oczekiwania: " + statistics.getMaxWaitTime());
    }
}
