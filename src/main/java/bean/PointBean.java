package bean;

import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import model.Point;
import service.HitChecker;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Named("pointBean")
@SessionScoped
public class PointBean implements Serializable {
    private double x = 0;
    private double y = 0;
    private double r = 1;
    private final List<Point> history = new ArrayList<>();

    public double getX() { return x; }
    public void setX(double x) { this.x = x; }
    public double getY() { return y; }
    public void setY(double y) { this.y = y; }
    public double getR() { return r; }
    public void setR(double r) { this.r = r; }
    public List<Point> getHistory() { return history; }

    public void check() {
        boolean hit = HitChecker.isHit(x, y, r);
        history.add(new Point(x, y, r, hit, LocalDateTime.now()));
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Точка добавлена", null));
    }

    public void checkFromCanvas() {
        boolean hit = HitChecker.isHit(x, y, r);
        history.add(new Point(x, y, r, hit, LocalDateTime.now()));
    }

    public void clear() {
        history.clear();
    }
}