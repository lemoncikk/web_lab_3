package lab4.model;

import java.time.Instant;

public record ReportSummary(long id, long versionAId, long versionBId, int r, Instant createdAt,
                            int total, int bothHit, int bothMiss, int appeared, int disappeared) { }
