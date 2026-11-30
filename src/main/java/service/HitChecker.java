package service;

public final class HitChecker {
    private HitChecker() {}

    public static boolean isHit(double x, double y, double r) {
        if (r <= 0) return false;

        if (x <= 0 && y >= 0 && x*x + y*y <= r*r) return true;

        if (x >= -r && x <= -r/2 && y >= 0 && y <= r/2 && y <= x + r) return true;

        if (x >= 0 && x <= r/2 && y >= -r && y <= -r/2) return true;

        return false;
    }
}
