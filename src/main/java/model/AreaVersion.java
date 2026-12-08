package model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.time.Instant;

@Entity
@Table(name = "area_version")
public class AreaVersion implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "base_shape", nullable = false, updatable = false)
    private String baseShape;

    @Column(name = "offset_x", nullable = false, updatable = false)
    private double offsetX;

    @Column(name = "offset_y", nullable = false, updatable = false)
    private double offsetY;

    @Column(name = "rotation_deg", nullable = false, updatable = false)
    private double rotationDeg;

    @Column(name = "published_at", nullable = false, updatable = false)
    private Instant publishedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "published_by", updatable = false)
    private User publishedBy;

    protected AreaVersion() { }

    public AreaVersion(String baseShape, double offsetX, double offsetY, double rotationDeg, User publishedBy) {
        this.baseShape = baseShape;
        this.offsetX = offsetX;
        this.offsetY = offsetY;
        this.rotationDeg = rotationDeg;
        this.publishedBy = publishedBy;
        this.publishedAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getBaseShape() { return baseShape; }
    public double getOffsetX() { return offsetX; }
    public double getOffsetY() { return offsetY; }
    public double getRotationDeg() { return rotationDeg; }
    public Instant getPublishedAt() { return publishedAt; }
    public User getPublishedBy() { return publishedBy; }
}
