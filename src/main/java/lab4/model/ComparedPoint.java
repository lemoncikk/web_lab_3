package lab4.model;

import java.math.BigDecimal;

public record ComparedPoint(BigDecimal x, BigDecimal y, boolean hitA, boolean hitB) {

    public Outcome outcome() {
        return Outcome.of(hitA, hitB);
    }
}