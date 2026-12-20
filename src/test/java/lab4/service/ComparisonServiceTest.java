package lab4.service;

import lab4.model.AreaParams;
import lab4.model.ComparedPoint;
import lab4.model.ComparisonResult;
import lab4.model.VariantGrid;
import org.junit.jupiter.api.Test;
import service.HitChecker;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ComparisonServiceTest {

    private static final AreaParams BASE = new AreaParams(1, 0, 0, 0);

    private final ComparisonService service = new ComparisonService();

    private static AreaParams area(double dx, double dy, double rot) {
        return new AreaParams(2, dx, dy, rot);
    }

    @Test
    void gridHas9x21Points() {
        assertEquals(9, VariantGrid.xValues().size());

        List<BigDecimal> ys = VariantGrid.yValues();
        assertEquals(21, ys.size());
        assertEquals(0, ys.get(0).compareTo(new BigDecimal("-3")));
        assertEquals(0, ys.get(1).compareTo(new BigDecimal("-2.7")));
        assertEquals(0, ys.get(10).compareTo(BigDecimal.ZERO));
        assertEquals(0, ys.get(20).compareTo(new BigDecimal("3")));

        assertEquals(189, service.compare(BASE, BASE, 3).total());
    }

    @Test
    void handCountedHitsForR1() {
        ComparisonResult res = service.compare(BASE, BASE, 1);
        assertEquals(12, res.bothHit());
        assertEquals(189 - 12, res.bothMiss());
    }

    @Test
    void countsAddUpForAllR() {
        for (int r = VariantGrid.R_MIN; r <= VariantGrid.R_MAX; r++) {
            ComparisonResult res = service.compare(BASE, area(2, -1, 30), r);
            assertEquals(res.total(),
                    res.bothHit() + res.bothMiss() + res.appeared() + res.disappeared());
            assertEquals(res.appeared() + res.disappeared(), res.changed().size());
            for (ComparedPoint p : res.changed()) {
                assertNotEquals(p.hitA(), p.hitB());
            }
        }
    }

    @Test
    void identicalAreasHaveNoChanges() {
        ComparisonResult res = service.compare(BASE, BASE, 3);
        assertEquals(0, res.appeared());
        assertEquals(0, res.disappeared());
        assertTrue(res.changed().isEmpty());
    }

    @Test
    void swappingVersionsSwapsAppearedAndDisappeared() {
        AreaParams b = area(2, -1, 0);
        ComparisonResult ab = service.compare(BASE, b, 3);
        ComparisonResult ba = service.compare(b, BASE, 3);

        assertEquals(ab.appeared(), ba.disappeared());
        assertEquals(ab.disappeared(), ba.appeared());
        assertEquals(ab.bothHit(), ba.bothHit());
        assertEquals(ab.bothMiss(), ba.bothMiss());
    }

    @Test
    void areaMovedFarAwayLosesAllHits() {
        int hitsInA = service.compare(BASE, BASE, 3).bothHit();
        assertTrue(hitsInA > 0);

        ComparisonResult res = service.compare(BASE, area(100, 0, 0), 3);
        assertEquals(0, res.bothHit());
        assertEquals(0, res.appeared());
        assertEquals(hitsInA, res.disappeared());
    }

    @Test
    void fullRotationChangesNothing() {
        ComparisonResult res = service.compare(BASE, area(0, 0, 360), 3);
        assertTrue(res.changed().isEmpty());
    }

    @Test
    void contourPointMovesTogetherWithArea() {
        assertTrue(HitChecker.isHit(0, 2, 2, 0, 0, 0));
        assertTrue(HitChecker.isHit(2, 1, 2, 2, -1, 0));
        assertFalse(HitChecker.isHit(0, 2, 2, 2, -1, 0));
    }

    @Test
    void rejectsRadiusOutsideVariantRange() {
        assertThrows(IllegalArgumentException.class, () -> service.compare(BASE, BASE, 0));
        assertThrows(IllegalArgumentException.class, () -> service.compare(BASE, BASE, 6));
    }
}