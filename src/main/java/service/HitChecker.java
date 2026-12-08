package service;

public final class HitChecker {
    private HitChecker() {}

    public static boolean isHit(double x, double y, double r) {
        if (r <= 0) return false;

        if (x >= -r && x <= 0 && y >= 0 && y <= x + r) {
            return true;
        }

        if (x >= 0 && y >= 0 && (x * x + y * y) <= (r / 2) * (r / 2)) {
            return true;
        }
        if (x >= 0 && x <= r && y >= -r && y <= 0) {
            return true;
        }

        return false;
    }

    public static boolean isHit(double x, double y, double r,
                                double offsetX, double offsetY, double rotationDeg) {
        double dx = x - offsetX;
        double dy = y - offsetY;
        double a = Math.toRadians(-rotationDeg);
        double cos = Math.cos(a);
        double sin = Math.sin(a);
        double lx = dx * cos - dy * sin;
        double ly = dx * sin + dy * cos;
        lx = Math.round(lx * 1e9) / 1e9;
        ly = Math.round(ly * 1e9) / 1e9;
        return isHit(lx, ly, r);
    }
}
