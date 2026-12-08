package model;

import jakarta.annotation.Resource;
import jakarta.enterprise.context.ApplicationScoped;

import javax.sql.DataSource;
import java.time.OffsetDateTime;
import java.util.function.Consumer;


public record ExportRow(double x, double y, double r, boolean hit, OffsetDateTime checkedAt) {}
