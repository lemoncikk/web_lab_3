package model;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.io.Serializable;

public class DraftRequest implements Serializable {
    @NotNull
    @DecimalMin("-5")
    @DecimalMax("5")
    private Double offsetX;

    @NotNull
    @DecimalMin("-5")
    @DecimalMax("5")
    private Double offsetY;

    @NotNull
    @DecimalMin("0")
    @DecimalMax(value = "360", inclusive = false)
    private Double rotationDeg;

    private Long expectedVersion;

    public Double getOffsetX() {
        return offsetX;
    }

    public Double getOffsetY() {
        return offsetY;
    }

    public Double getRotationDeg() {
        return rotationDeg;
    }

    public Long getExpectedVersion() {
        return expectedVersion;
    }

    public void setOffsetX(Double offsetX) {
        this.offsetX = offsetX;
    }

    public void setOffsetY(Double offsetY) {
        this.offsetY = offsetY;
    }

    public void setRotationDeg(Double rotationDeg) {
        this.rotationDeg = rotationDeg;
    }

    public void setExpectedVersion(Long expectedVersion) {
        this.expectedVersion = expectedVersion;
    }
}
