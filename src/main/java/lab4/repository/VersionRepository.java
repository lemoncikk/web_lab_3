package lab4.repository;

import lab4.model.AreaParams;
import lab4.model.VersionOption;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.awt.geom.Area;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class VersionRepository {
    private final JdbcTemplate jdbc;

    public VersionRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<VersionOption> findOptions() {
        return jdbc.query(
                "select id, published_at from area_version order by id desc",
                (rs, i) -> new VersionOption(
                        rs.getLong("id"),
                        rs.getObject("published_at", OffsetDateTime.class).toInstant()
                        ));
    }

    public Optional<AreaParams> findParams(long id) {
        List<AreaParams> params = jdbc.query(
                "select id, offset_x, offset_y, rotation_deg from area_version where id = ? ",
                (rs, i) -> new AreaParams(
                        rs.getLong("id"),
                        rs.getDouble("offset_x"),
                        rs.getDouble("offset_y"),
                        rs.getDouble("rotation_deg")
                ), id);
        return params.stream().findFirst();
    }
}
