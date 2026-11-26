package agh.po.symulator;

import java.util.Arrays;
import java.util.Vector;

public class Position {
    double x;
    double y;

    public String getPos() {
        return "(" + x + ", " + y + ")";
    }

    public Position(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public void moveTo(double dt, double speed, Position destination) {
        double xVect = destination.x - this.x;
        double yVect = destination.y - this.y;
        double c = Math.sqrt(xVect*xVect + yVect*yVect);
        double moveX = dt * xVect * speed / c;
        double moveY = dt * yVect * speed / c;
        this.x += moveX;
        this.y += moveY;

        if(c < speed * dt){
            this.x = destination.x;
            this.y = destination.y;
        }
    }
}
