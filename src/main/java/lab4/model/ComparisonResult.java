package lab4.model;

import java.util.List;

public record ComparisonResult(int total, int bothHit, int bothMiss,
                               int appeared, int disappeared,
                               List<ComparedPoint> changed) {

    public ComparisonResult {
        changed = List.copyOf(changed);
    }
}