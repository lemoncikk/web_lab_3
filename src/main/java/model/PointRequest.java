package model;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.io.Serializable;
import java.math.BigDecimal;

public class PointRequest implements Serializable {

    @NotNull(message = "Выберите X")
    @Min(value = -5, message = "X должен быть от -5 до 3")
    @Max(value = 3, message = "X должен быть от -5 до 3")
    private Integer x;

    @NotNull(message = "Введите Y")
    @DecimalMin(value = "-3", message = "Y должен быть от -3 до 3")
    @DecimalMax(value = "3", message = "Y должен быть от -3 до 3")
    private BigDecimal y;

    @NotNull(message = "Выберите R")
    @Min(value = 1, message = "R должен быть от 1 до 5")
    @Max(value = 5, message = "R должен быть от 1 до 5")
    private Integer r;

    public Integer getX() { return x; }
    public void setX(Integer x) { this.x = x; }
    public BigDecimal getY() { return y; }
    public void setY(BigDecimal y) { this.y = y; }
    public Integer getR() { return r; }
    public void setR(Integer r) { this.r = r; }
}