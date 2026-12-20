package lab4.service;

import lab4.model.AreaParams;
import lab4.model.ComparedPoint;
import lab4.model.ComparisonResult;
import lab4.model.VariantGrid;
import org.springframework.stereotype.Service;
import service.HitChecker;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class ComparisonService {

    public ComparisonResult compare(AreaParams a, AreaParams b, int r) {
        if (r < VariantGrid.R_MIN || r > VariantGrid.R_MAX) {
            throw new IllegalArgumentException("R вне диапазона варианта: " + r);
        }

        List<BigDecimal> xs = VariantGrid.xValues();
        List<BigDecimal> ys = VariantGrid.yValues();

        int bothHit = 0;
        int bothMiss = 0;
        int appeared = 0;
        int disappeared = 0;
        List<ComparedPoint> changed = new ArrayList<>();

        for (BigDecimal x : xs) {
            for (BigDecimal y : ys) {
                double dx = x.doubleValue();
                double dy = y.doubleValue();
                boolean hitA = HitChecker.isHit(dx, dy, r, a.offsetX(), a.offsetY(), a.rotationDeg());
                boolean hitB = HitChecker.isHit(dx, dy, r, b.offsetX(), b.offsetY(), b.rotationDeg());

                if (hitA && hitB) {
                    bothHit++;
                } else if (!hitA && !hitB) {
                    bothMiss++;
                } else {
                    if (hitB) {
                        appeared++;
                    } else {
                        disappeared++;
                    }
                    changed.add(new ComparedPoint(x, y, hitA, hitB));
                }
            }
        }
        return new ComparisonResult(xs.size() * ys.size(),
                bothHit, bothMiss, appeared, disappeared, changed);
    }
}