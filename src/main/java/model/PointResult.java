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
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@Entity
@Table(name = "point_result")
public class PointResult implements Serializable {

    private static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss").withZone(ZoneId.systemDefault());

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, updatable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "area_version_id", nullable = false, updatable = false)
    private AreaVersion areaVersion;

    @Column(nullable = false, updatable = false)
    private double x;

    @Column(nullable = false, updatable = false)
    private double y;

    @Column(nullable = false, updatable = false)
    private double r;

    @Column(nullable = false, updatable = false)
    private boolean hit;

    @Column(name = "checked_at", nullable = false, updatable = false)
    private Instant checkedAt;

    protected PointResult() { }

    public PointResult(User user, AreaVersion areaVersion, double x, double y, double r, boolean hit) {
        this.user = user;
        this.areaVersion = areaVersion;
        this.x = x;
        this.y = y;
        this.r = r;
        this.hit = hit;
        this.checkedAt = Instant.now();
    }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public AreaVersion getAreaVersion() { return areaVersion; }
    public double getX() { return x; }
    public double getY() { return y; }
    public double getR() { return r; }
    public boolean isHit() { return hit; }
    public Instant getCheckedAt() { return checkedAt; }

    public String getTimeFormatted() {
        return FORMAT.format(checkedAt);
    }
}