package lab4.repository;

import lab4.model.ComparedPoint;
import lab4.model.ComparisonResult;
import lab4.model.ReportStats;
import lab4.model.ReportSummary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class ReportRepository {
    private final JdbcTemplate jdbc;

    public ReportRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public long insert(long userId, long versionAId, long versionBId, int r, ComparisonResult result) {
        return jdbc.queryForObject(
                "insert into comparison_report (user_id, version_a_id, version_b_id, r, total_points," +
                        "both_hit, both_miss, appeared, disappeared) values (?, ?, ?, ?, ?, ?, ?, ?, ?) returning id",
                Long.class,
                userId, versionAId, versionBId, r,
                result.total(), result.bothHit(), result.bothMiss(),
                result.appeared(), result.disappeared()
        );
    }

    public void insertPoints(long reportId, List<ComparedPoint> points) {
        jdbc.batchUpdate("insert into comparison_point (report_id, x, y, hit_a, hit_b)" +
                        "values (?, ?, ?, ?, ?)",
                points, 100,
                (ps, p) -> {
                    ps.setLong(1, reportId);
                    ps.setBigDecimal(2, p.x());
                    ps.setBigDecimal(3, p.y());
                    ps.setBoolean(4, p.hitA());
                    ps.setBoolean(5, p.hitB());
                });
    }

    public Optional<ReportSummary> findSummary(long id, long userId) {
        return jdbc.query("select id, version_a_id, version_b_id, r, created_at, " +
                                "total_points, both_hit, both_miss, appeared, disappeared " +
                                "from comparison_report where id = ? and user_id = ?",
                (rs, i) -> new ReportSummary(
                        rs.getLong("id"),
                        rs.getLong("version_a_id"),
                        rs.getLong("version_b_id"),
                        rs.getInt("r"),
                        rs.getObject("created_at", OffsetDateTime.class).toInstant(),
                        rs.getInt("total_points"),
                        rs.getInt("both_hit"),
                        rs.getInt("both_miss"),
                        rs.getInt("appeared"),
                        rs.getInt("disappeared")
                ), id, userId)
                .stream().findFirst();
    }

    public List<ReportSummary> findByUser(long userId) {
        return jdbc.query("select id, version_a_id, version_b_id, r, created_at, " +
                        "total_points, both_hit, both_miss, appeared, disappeared " +
                        "from comparison_report where user_id = ? " +
                "order by created_at desc, id desc",
                (rs, i) -> new ReportSummary(
                        rs.getLong("id"),
                        rs.getLong("version_a_id"),
                        rs.getLong("version_b_id"),
                        rs.getInt("r"),
                        rs.getObject("created_at", OffsetDateTime.class).toInstant(),
                        rs.getInt("total_points"),
                        rs.getInt("both_hit"),
                        rs.getInt("both_miss"),
                        rs.getInt("appeared"),
                        rs.getInt("disappeared")
                ), userId
                );
    }

    public List<ComparedPoint> findPoints (long reportId) {
        return jdbc.query("select x, y, hit_a, hit_b " +
                "from comparison_point where report_id = ?",
                (rs, i) -> new ComparedPoint(
                        rs.getBigDecimal("x"),
                        rs.getBigDecimal("y"),
                        rs.getBoolean("hit_a"),
                        rs.getBoolean("hit_b")
                ), reportId
        );
    }

    public ReportStats stats(long userId) {
        return jdbc.queryForObject(
                "select coalesce(sum(total_points), 0), coalesce(sum(appeared), 0), " +
                        "coalesce(sum(disappeared), 0), count(*) " +
                        "from comparison_report where user_id = ?",
                (rs, i) -> new ReportStats(
                        rs.getLong(1), rs.getLong(2), rs.getLong(3),
                        rs.getInt(4)
                ), userId);
    }

    public int deleteByUser(long userId) {
        return jdbc.update("delete from comparison_report where user_id = ?", userId);
    }

    public void markCleared(long userId) {
        jdbc.update("insert into report_cleanup (user_id, cleared_at) values (?, now()) " +
                "on conflict (user_id) do update set cleared_at = excluded.cleared_at", userId);
    }

    public Optional<Instant> lastCleared(long userId) {
        return jdbc.query("select cleared_at from report_cleanup where user_id = ?",
                (rs, i) -> rs.getObject(1, OffsetDateTime.class).toInstant(), userId)
                .stream().findFirst();
    }

}
