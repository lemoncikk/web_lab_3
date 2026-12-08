package model;

import java.io.Serializable;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class DraftView implements Serializable {
    private static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss").withZone(ZoneId.systemDefault());

    private final double offsetX;
    private final double offsetY;
    private final double rotationDeg;
    private final long version;
    private final Instant updatedAt;
    private final String updatedByName;

    public DraftView(double offsetX, double offsetY, double rotationDeg,
                     long version, Instant updatedAt, String updatedByName) {
        this.offsetX = offsetX;
        this.offsetY = offsetY;
        this.rotationDeg = rotationDeg;
        this.version = version;
        this.updatedAt = updatedAt;
        this.updatedByName = updatedByName;
    }

    public double getOffsetX() { return offsetX; }
    public double getOffsetY() { return offsetY; }
    public double getRotationDeg() { return rotationDeg; }
    public long getVersion() { return version; }
    public String getUpdatedByName() { return updatedByName == null ? "—" : updatedByName; }
    public String getUpdatedAtFormatted() { return updatedAt == null ? "—" : FORMAT.format(updatedAt); }
}
