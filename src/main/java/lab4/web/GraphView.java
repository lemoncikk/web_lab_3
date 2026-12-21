package lab4.web;

import lab4.model.AreaParams;
import lab4.model.Outcome;
import lab4.model.ReportDetails;

import java.util.ArrayList;
import java.util.List;

public record GraphView(int size, int center, int scale, int extent,
                        Contour a, Contour b, List<Dot> dots) {
    public record Contour(double tx, double ty, double rot, double r) { }
    public record Dot(int index, double cx, double cy, boolean appeared) {}

    private static final int SCALE = 30;

    public static GraphView of(ReportDetails d) {
        int r = d.summary().r();
        AreaParams a = d.a();
        AreaParams b = d.b();
        double maxShift = Math.max(
                Math.max(Math.abs(a.offsetX()), Math.abs(a.offsetY())),
                Math.max(Math.abs(b.offsetX()), Math.abs(b.offsetY()))
        );
        int extent = Math.min(6, (int) Math.ceil(1.5 * r + maxShift + 1));
        int center = SCALE*extent;

        List<Dot> dots = new ArrayList<>();
        int i = 0;
        for (var p : d.changed()) {
            dots.add(new Dot(i++,
                    round(center + p.x().doubleValue() * SCALE),
                    round(center - p.y().doubleValue() * SCALE),
                    p.outcome() == Outcome.APPEARED));
        }
        return new GraphView(2 * center, center, SCALE, extent,
                contour(a, center, r), contour(b, center, r), dots);
    }

    private static Contour contour(AreaParams p, int center, int r) {
        return new Contour(round(center + p.offsetX() * SCALE),
                round(center - p.offsetY() * SCALE),
                round(-p.rotationDeg()),
                r * SCALE);
    }

    private static double round(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
