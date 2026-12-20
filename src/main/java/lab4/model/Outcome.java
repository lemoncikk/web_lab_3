package lab4.model;

public enum Outcome {
    BOTH_HIT,
    BOTH_MISS,
    APPEARED,
    DISAPPEARED;

    public static Outcome of(boolean hitA, boolean hitB) {
        if (hitA && hitB) return BOTH_HIT;
        if (!hitA && !hitB) return BOTH_MISS;
        return hitB ? APPEARED : DISAPPEARED;
    }
}