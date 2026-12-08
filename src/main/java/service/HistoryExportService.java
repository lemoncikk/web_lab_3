package service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import repository.PointExportRepository;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.util.Locale;

@ApplicationScoped
public class HistoryExportService {

    @Inject
    private PointExportRepository history;

    @Transactional
    public void writeCsv(Long userId, Writer out) throws IOException {
        out.write("x;y;r;hit;checked_at\n");
        history.forEachByUser(userId, row -> {
            try {
                out.write(row.x() + ";" +
                        row.y() + ";" + row.r() +
                        ";" + row.hit() + ";" +
                        row.checkedAt() + "\n");
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }

        });
    }
}
