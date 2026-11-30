package model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Point implements Serializable {
    private double x, y, r;
    private boolean hit;
    private LocalDateTime time;

    public Point(double x, double y, double r, boolean hit, LocalDateTime time) {
        this.x = x; this.y = y; this.r = r;
        this.hit = hit; this.time = time;
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public double getR() { return r; }
    public boolean isHit() { return hit; }
    public LocalDateTime getTime() { return time; }

    public String getTimeFormatted() {
        return time.format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss"));
    }
}
