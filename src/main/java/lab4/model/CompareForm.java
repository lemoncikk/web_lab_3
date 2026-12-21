package lab4.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class CompareForm {
    @NotNull(message = "Выберите версию А")
    private Long versionA;

    @NotNull(message = "Выберите версию B")
    private Long versionB;

    @NotNull(message = "Выберите R")
    @Min(value = 1, message = "R от 1 до 5")
    @Max(value = 5, message = "R от 1 до 5")
    private Integer r;

    public Long getVersionA() {
        return versionA;
    }

    public void setVersionA(Long versionA) {
        this.versionA = versionA;
    }

    public Long getVersionB() {
        return versionB;
    }

    public void setVersionB(Long versionB) {
        this.versionB = versionB;
    }

    public Integer getR() {
        return r;
    }

    public void setR(Integer r) {
        this.r = r;
    }
}
