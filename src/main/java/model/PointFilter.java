package model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class PointFilter implements Serializable {
    private LocalDateTime from;
    private LocalDateTime until;
    private PointHitFilter pointHitFilter = PointHitFilter.ALL;
    private Long areaVersionId;

    public LocalDateTime getFrom() {
        return from;
    }

    public void setFrom(LocalDateTime from) {
        this.from = from;
    }

    public LocalDateTime getUntil() {
        return until;
    }

    public void setUntil(LocalDateTime until) {
        this.until = until;
    }

    public PointHitFilter getPointHitFilter() {
        return pointHitFilter;
    }

    public void setPointHitFilter(PointHitFilter pointHitFilter) {
        this.pointHitFilter = pointHitFilter;
    }

    public Long getAreaVersionId() {
        return areaVersionId;
    }

    public void setAreaVersionId(Long areaVersionId) {
        this.areaVersionId = areaVersionId;
    }

    public void clear() {
        from = null;
        until = null;
        pointHitFilter = PointHitFilter.ALL;
        areaVersionId = null;
    }
}
