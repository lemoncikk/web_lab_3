package model;

import java.io.Serializable;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class VersionRow implements Serializable {
    private static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss").withZone(ZoneId.systemDefault());

    private final long id;
    private final String baseShape;
    private final double offsetX;
    private final double offsetY;
    private final double rotationDeg;
    private final Instant publishedAt;
    private final String publishedByName;

    public VersionRow(long id, String baseShape, double offsetX, double offsetY,
                      double rotationDeg, Instant publishedAt, String publishedByName) {
        this.id = id;
        this.baseShape = baseShape;
        this.offsetX = offsetX;
        this.offsetY = offsetY;
        this.rotationDeg = rotationDeg;
        this.publishedAt = publishedAt;
        this.publishedByName = publishedByName;
    }

    public long getId() { return id; }
    public String getBaseShape() { return baseShape; }
    public double getOffsetX() { return offsetX; }
    public double getOffsetY() { return offsetY; }
    public double getRotationDeg() { return rotationDeg; }
    public String getPublishedByName() { return publishedByName == null ? "—" : publishedByName; }
    public String getPublishedAtFormatted() { return publishedAt == null ? "—" : FORMAT.format(publishedAt); }
}
