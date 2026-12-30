package agh.po.sluza.view;

import agh.po.sluza.model.ship.Direction;
import agh.po.sluza.model.ship.Ship;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

class ShipSprite {
    static final double UNIT = 34; // Piksele na jednostkę długości statku

    private final Ship ship;
    private double left;

    ShipSprite(Ship ship, double left) {
        this.ship = ship;
        this.left = left;
    }

    Ship getShip() {
        return ship;
    }

    double getLeft() {
        return left;
    }

    double getWidth() {
        return ship.getLength() * UNIT;
    }

    double getCenter() {
        return left + getWidth() / 2;
    }

    void moveTowards(double target, double maxStep) {
        double distance = target - left;
        left += Math.signum(distance) * Math.min(Math.abs(distance), maxStep);
    }

    void draw(GraphicsContext gc, double waterY) {
        double width = getWidth() - 4;
        gc.save();
        gc.translate(getCenter(), waterY);
        gc.save();
        if (ship.getDirection() == Direction.DOWN) {
            gc.scale(-1, 1); // Dziób zawsze w kierunku płynięcia
        }
        gc.translate(-width / 2, 0);
        switch (ship.getType()) {
            case PASSENGER_BOAT -> drawPassengerBoat(gc, width);
            case CARGO_SHIP -> drawCargoShip(gc, width);
            case BARGE -> drawBarge(gc, width);
        }
        gc.restore();
        gc.setFill(Color.web("#14283a"));
        gc.setFont(Font.font(12));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText("#" + ship.getId(), 0, -34);
        gc.restore();
    }

    private void drawHull(GraphicsContext gc, double width, double bow, Color color) {
        gc.setFill(color);
        gc.fillPolygon(new double[]{0, width, width - bow, 5}, new double[]{-9, -9, 10, 10}, 4);
    }

    private void drawPassengerBoat(GraphicsContext gc, double width) {
        gc.setFill(Color.WHITE);
        gc.fillRoundRect(4, -21, width - 13, 13, 5, 5);
        gc.setFill(Color.web("#3b82c4"));
        gc.fillRect(7, -18, 5, 5);
        gc.fillRect(14, -18, 5, 5);
        drawHull(gc, width, 9, Color.web("#1f5f99"));
    }

    private void drawCargoShip(GraphicsContext gc, double width) {
        gc.setFill(Color.WHITE);
        gc.fillRect(5, -28, 16, 20);
        Color[] containers = {Color.web("#e0a030"), Color.web("#3f8f5f"), Color.web("#c65b3c")};
        for (int i = 0; i < containers.length; i++) {
            gc.setFill(containers[i]);
            gc.fillRect(25 + i * 18, -21, 16, 12);
        }
        drawHull(gc, width, 14, Color.web("#a03434"));
    }

    private void drawBarge(GraphicsContext gc, double width) {
        gc.setFill(Color.web("#4a4a4a"));
        gc.fillPolygon(new double[]{26, 45, 66, 88, 108, 122}, new double[]{-9, -21, -15, -23, -15, -9}, 6);
        gc.setFill(Color.web("#e8dcc0"));
        gc.fillRect(5, -24, 14, 16);
        drawHull(gc, width, 8, Color.web("#6b4b2f"));
    }
}
