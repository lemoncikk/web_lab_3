package lab4.model;

import java.util.List;

public record ReportDetails(ReportSummary summary, AreaParams a, AreaParams b, List<ComparedPoint> changed) { }
