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
}
