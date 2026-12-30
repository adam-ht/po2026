package agh.po.sluza.view;

import agh.po.sluza.model.lock.LockListener;
import agh.po.sluza.model.sim.SimulationSnapshot;

public interface SimulationView extends LockListener {
    void render(SimulationSnapshot snapshot);
    void showMessage(String text);
}
