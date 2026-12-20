package lab4.model;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.IntStream;

public final class VariantGrid {

    public static final int X_MIN = -5;
    public static final int X_MAX = 3;
    public static final BigDecimal Y_MIN = new BigDecimal("-3");
    public static final BigDecimal Y_MAX = new BigDecimal("3");
    public static final int Y_COUNT = 21;
    public static final int R_MIN = 1;
    public static final int R_MAX = 5;

    private VariantGrid() { }

    public static List<BigDecimal> xValues() {
        return IntStream.rangeClosed(X_MIN, X_MAX)
                .mapToObj(BigDecimal::valueOf)
                .toList();
    }

    public static List<BigDecimal> yValues() {
        BigDecimal step = Y_MAX.subtract(Y_MIN).divide(BigDecimal.valueOf(Y_COUNT - 1));
        return IntStream.range(0, Y_COUNT)
                .mapToObj(i -> Y_MIN.add(step.multiply(BigDecimal.valueOf(i))))
                .toList();
    }
}