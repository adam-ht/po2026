package agh.po.sluza.view;

import agh.po.sluza.model.lock.GateState;
import agh.po.sluza.model.lock.LockPhase;
import agh.po.sluza.model.ship.Direction;
import agh.po.sluza.model.ship.Ship;
import agh.po.sluza.model.sim.SimulationSnapshot;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

class LockCanvas extends Canvas { // Przekrój śluzy z boku: dolna woda z lewej, górna z prawej
    private static final double WORLD_WIDTH = 1040;
    private static final double WORLD_HEIGHT = 520;
    private static final double GATE_WIDTH = 16;
    private static final double GATE_TOP = 225;
    private static final double GATE_LIFT = 130;
    private static final double LOWER_WATER_Y = 390;
    private static final double UPPER_WATER_Y = 260;
    private static final double LOWER_BED_Y = 460;
    private static final double UPPER_BED_Y = 330;
    private static final double GAP = 8;
    private static final double PIXELS_PER_TICK = 120;
    private static final Color CONCRETE = Color.web("#8b949c");
    private static final Color WATER = Color.web("#3f8fc9");

    private final double lowerLevel;
    private final double upperLevel;
    private final double chamberLeft;
    private final double chamberRight;
    private final List<ShipSprite> waiting = new ArrayList<>();
    private final List<ShipSprite> inChamber = new ArrayList<>();
    private final List<ShipSprite> leaving = new ArrayList<>();
    private double chamberWaterY = LOWER_WATER_Y;
    private double lowerGateLift = 0; // 0 = zamknięta, 1 = otwarta
    private double upperGateLift = 0;
    private long tickMillis = 250;
    private long lastFrame = System.nanoTime();

    LockCanvas(double lowerLevel, double upperLevel, int chamberCapacity) {
        this.lowerLevel = lowerLevel;
        this.upperLevel = upperLevel;
        double chamberWidth = chamberCapacity * ShipSprite.UNIT + 2 * GAP;
        this.chamberLeft = (WORLD_WIDTH - chamberWidth) / 2;
        this.chamberRight = chamberLeft + chamberWidth;
    }

    @Override
    public boolean isResizable() {
        return true;
    }

    void setTickMillis(long tickMillis) {
        this.tickMillis = Math.max(1, tickMillis);
    }

    void shipArrived(Ship ship) {
        double width = ship.getLength() * ShipSprite.UNIT;
        waiting.add(new ShipSprite(ship, ship.getDirection() == Direction.UP ? -width : WORLD_WIDTH));
    }

    void shipBoarded(Ship ship) {
        moveSprite(ship, waiting, inChamber);
    }

    void shipExited(Ship ship) {
        moveSprite(ship, inChamber, leaving);
    }

    private void moveSprite(Ship ship, List<ShipSprite> from, List<ShipSprite> to) {
        for (Iterator<ShipSprite> iterator = from.iterator(); iterator.hasNext(); ) {
            ShipSprite sprite = iterator.next();
            if (sprite.getShip().getId() == ship.getId()) {
                iterator.remove();
                to.add(sprite);
                return;
            }
        }
    }

    void draw(SimulationSnapshot snapshot) {
        long now = System.nanoTime();
        double ticks = Math.min((now - lastFrame) / 1_000_000.0, 100) / tickMillis;
        lastFrame = now;
        moveShips(snapshot, ticks * PIXELS_PER_TICK);
        moveLock(snapshot, ticks);

        GraphicsContext gc = getGraphicsContext2D();
        gc.setFill(Color.web("#dcebf5"));
        gc.fillRect(0, 0, getWidth(), getHeight());
        double scale = Math.min(getWidth() / WORLD_WIDTH, getHeight() / WORLD_HEIGHT);
        gc.save();
        gc.translate((getWidth() - WORLD_WIDTH * scale) / 2, (getHeight() - WORLD_HEIGHT * scale) / 2);
        gc.scale(scale, scale);
        gc.beginPath();
        gc.rect(0, 0, WORLD_WIDTH, WORLD_HEIGHT);
        gc.clip();
        drawScene(gc, snapshot);
        gc.restore();
    }

    private void moveShips(SimulationSnapshot snapshot, double maxStep) {
        double upFront = chamberLeft - GATE_WIDTH - 3 * GAP;
        double downFront = chamberRight + GATE_WIDTH + 3 * GAP;
        for (ShipSprite sprite : waiting) {
            if (isBoarding(sprite.getShip(), snapshot)) {
                sprite.moveTowards(chamberSlot(sprite, inChamber.size()), maxStep);
            } else if (sprite.getShip().getDirection() == Direction.UP) {
                upFront -= sprite.getWidth();
                sprite.moveTowards(upFront, maxStep);
                upFront -= GAP;
            } else {
                sprite.moveTowards(downFront, maxStep);
                downFront += sprite.getWidth() + GAP;
            }
        }
        for (int i = 0; i < inChamber.size(); i++) {
            inChamber.get(i).moveTowards(chamberSlot(inChamber.get(i), i), maxStep);
        }
        for (ShipSprite sprite : leaving) {
            sprite.moveTowards(sprite.getShip().getDirection() == Direction.UP ? WORLD_WIDTH : -sprite.getWidth(), maxStep);
        }
        leaving.removeIf(sprite -> sprite.getLeft() >= WORLD_WIDTH || sprite.getLeft() <= -sprite.getWidth());
    }

    // Wpływający statek nie jest już w kolejce ze snapshotu, a jeszcze nie ma go w komorze
    private boolean isBoarding(Ship ship, SimulationSnapshot snapshot) {
        List<String> queue = ship.getDirection() == Direction.UP ? snapshot.upQueue() : snapshot.downQueue();
        return snapshot.phase() == LockPhase.BOARDING && ship.getDirection() == snapshot.currentDirection()
                && !queue.contains(ship.getDescription());
    }

    // Pierwszy statek staje najbliżej bramy wyjściowej
    private double chamberSlot(ShipSprite sprite, int index) {
        double before = 0;
        for (ShipSprite other : inChamber.subList(0, index)) {
            before += other.getWidth();
        }
        return sprite.getShip().getDirection() == Direction.UP
                ? chamberRight - GAP - before - sprite.getWidth()
                : chamberLeft + GAP + before;
    }

    private void moveLock(SimulationSnapshot snapshot, double ticks) {
        double targetY = LOWER_WATER_Y + (snapshot.waterLevel() - lowerLevel) / (upperLevel - lowerLevel) * (UPPER_WATER_Y - LOWER_WATER_Y);
        chamberWaterY += (targetY - chamberWaterY) * Math.min(1, ticks * 1.5);
        lowerGateLift = moveGate(lowerGateLift, snapshot.lowerGateState(), chamberLeft - GATE_WIDTH, ticks);
        upperGateLift = moveGate(upperGateLift, snapshot.upperGateState(), chamberRight, ticks);
    }

    private double moveGate(double lift, GateState state, double gateX, double ticks) {
        boolean opening = state == GateState.OPENING || state == GateState.OPEN;
        double step = ticks / 3;
        if (opening) {
            return Math.min(1, lift + step);
        }
        return isShipUnder(gateX) ? lift : Math.max(0, lift - step);
    }

    private boolean isShipUnder(double gateX) {
        return overlaps(waiting, gateX) || overlaps(inChamber, gateX) || overlaps(leaving, gateX);
    }

    private boolean overlaps(List<ShipSprite> sprites, double gateX) {
        return sprites.stream().anyMatch(sprite ->
                sprite.getLeft() < gateX + GATE_WIDTH && sprite.getLeft() + sprite.getWidth() > gateX);
    }

    private void drawScene(GraphicsContext gc, SimulationSnapshot snapshot) {
        double lowerGateX = chamberLeft - GATE_WIDTH;

        // Statki są za półprzezroczystą wodą, więc widać ich zanurzenie
        leaving.forEach(sprite -> sprite.draw(gc, waterYAt(sprite.getCenter()) - 7));
        waiting.forEach(sprite -> sprite.draw(gc, waterYAt(sprite.getCenter())));
        inChamber.forEach(sprite -> sprite.draw(gc, waterYAt(sprite.getCenter())));

        gc.setFill(WATER.deriveColor(0, 1, 1, 0.75));
        gc.fillRect(0, LOWER_WATER_Y, lowerGateX, LOWER_BED_Y - LOWER_WATER_Y);
        gc.fillRect(lowerGateX, chamberWaterY, chamberRight - lowerGateX, LOWER_BED_Y - chamberWaterY);
        gc.fillRect(chamberRight, UPPER_WATER_Y, WORLD_WIDTH - chamberRight, UPPER_BED_Y - UPPER_WATER_Y);

        gc.setFill(CONCRETE);
        gc.fillRect(0, LOWER_BED_Y, WORLD_WIDTH, WORLD_HEIGHT - LOWER_BED_Y);
        gc.fillRect(chamberRight, UPPER_BED_Y, WORLD_WIDTH - chamberRight, WORLD_HEIGHT - UPPER_BED_Y);

        drawGate(gc, "Brama dolna", lowerGateX, LOWER_BED_Y, lowerGateLift, snapshot.lowerGateState());
        drawGate(gc, "Brama górna", chamberRight, UPPER_BED_Y, upperGateLift, snapshot.upperGateState());
        drawTexts(gc, snapshot);
    }

    private double waterYAt(double x) {
        if (x < chamberLeft - GATE_WIDTH / 2) {
            return LOWER_WATER_Y;
        }
        return x > chamberRight + GATE_WIDTH / 2 ? UPPER_WATER_Y : chamberWaterY;
    }

    private void drawGate(GraphicsContext gc, String name, double x, double bottom, double lift, GateState state) {
        Color color = switch (state) {
            case CLOSED -> Color.web("#c0392b");
            case OPENING, CLOSING -> Color.web("#e39a1c");
            case OPEN -> Color.web("#2e9e5b");
        };
        gc.setStroke(CONCRETE);
        gc.setLineWidth(3);
        gc.strokeRect(x - 3, GATE_TOP - GATE_LIFT - 6, GATE_WIDTH + 6, GATE_LIFT + 6);
        gc.setFill(color);
        gc.fillRect(x, GATE_TOP - lift * GATE_LIFT, GATE_WIDTH, bottom - GATE_TOP);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font(14));
        gc.fillText(name + ": " + Labels.describe(state), x + GATE_WIDTH / 2, GATE_TOP - GATE_LIFT - 16);
    }

    private void drawTexts(GraphicsContext gc, SimulationSnapshot snapshot) {
        double chamberCenter = (chamberLeft + chamberRight) / 2;
        gc.setFill(Color.web("#14283a"));
        gc.setFont(Font.font(15));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText("Kolejka w górę →: " + snapshot.upQueue().size(), chamberLeft / 2, 180);
        gc.fillText("← Kolejka w dół: " + snapshot.downQueue().size(), (chamberRight + WORLD_WIDTH) / 2, 180);
        gc.setFill(Color.WHITE);
        gc.fillText("Dolna woda", chamberLeft / 2, 490);
        gc.fillText(String.format("Komora, poziom wody: %.1f", snapshot.waterLevel()), chamberCenter, 490);
        gc.fillText("Górna woda", (chamberRight + WORLD_WIDTH) / 2, 490);
    }
}
