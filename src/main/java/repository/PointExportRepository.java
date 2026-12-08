package repository;

import jakarta.annotation.Resource;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import model.ExportRow;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.function.Consumer;

@ApplicationScoped
public class PointExportRepository {
    private final static int FETCH_SIZE = 500;

    @Resource(lookup = "java:jboss/datasources/Lab3DS")
    private DataSource dataSource;

    public void forEachByUser(Long userId, Consumer<ExportRow> consumer) {
        try (var conn = dataSource.getConnection();
             var ps = conn.prepareStatement("select x, y, r, hit, checked_at from point_result " +
                     "where user_id = ? order by checked_at desc, id desc")) {

            ps.setFetchSize(FETCH_SIZE);
            ps.setLong(1, userId);

            try (var rs = ps.executeQuery()) {
                while (rs.next()) {
                    var row = new ExportRow(rs.getDouble(1),
                            rs.getDouble(2),
                            rs.getDouble(3),
                            rs.getBoolean(4),
                            rs.getObject(5, OffsetDateTime.class));
                    consumer.accept(row);
                }
            } catch (SQLException e) {
                throw new IllegalStateException(e);
            }
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }
}
