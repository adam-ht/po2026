package agh.po.symulator;

import javafx.geometry.Pos;

public class Position {
    double x;
    double y;
    private static final double EPS = 1e-6;


    public String getPos() {
        return "(" + x + ", " + y + ")";
    }

    public Position(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public double distanceTo(Position destination) {
        double xVect = destination.x - this.x;
        double yVect = destination.y - this.y;
        return Math.sqrt(xVect*xVect + yVect*yVect);
    }

    public void moveTo(double dt, double speed, Position destination) {
        if(destination == null) {
            throw new NullPointerException("Destination cannot be null");
        }
        if(speed < 0) {
            throw new IllegalArgumentException("Speed cannot be negative");
        }
        if(dt < 0) {
            throw new IllegalArgumentException("Time cannot be negative");
        }

       double c =  distanceTo(destination);

        if(c <= speed * dt){
            this.x = destination.x;
            this.y = destination.y;
            return;
        }

        double xVect = destination.x - this.x;
        double yVect = destination.y - this.y;
        double moveX = dt * xVect * speed / c;
        double moveY = dt * yVect * speed / c;
        this.x += moveX;
        this.y += moveY;
    }

    public double getX(){
        return x;
    }

    public double getY(){
        return y;
    }

    public boolean matches(Position other) {
        return distanceTo(other) < EPS;
    }
}
