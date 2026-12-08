package model;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "area_draft")
public class AreaDraft {

    @Id
    private Long id;

    @Column(name = "offset_x", nullable = false)
    private double offsetX;

    @Column(name = "offset_y", nullable = false)
    private double offsetY;

    @Column(name = "rotation_deg", nullable = false)
    private double rotationDeg;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "updated_by")
    private User updatedBy;

    @Version
    private Long version;

    protected AreaDraft() { }

    public Long getId() { return id; }
    public double getOffsetX() { return offsetX; }
    public double getOffsetY() { return offsetY; }
    public double getRotationDeg() { return rotationDeg; }
    public Instant getUpdatedAt() { return updatedAt; }
    public User getUpdatedBy() { return updatedBy; }
    public Long getVersion() { return version; }

    public void setOffsetX(double offsetX) { this.offsetX = offsetX; }
    public void setOffsetY(double offsetY) { this.offsetY = offsetY; }
    public void setRotationDeg(double rotationDeg) { this.rotationDeg = rotationDeg; }
    public void touch(Instant updatedAt, User updatedBy) {
        this.updatedAt = updatedAt;
        this.updatedBy = updatedBy;
    }

}
