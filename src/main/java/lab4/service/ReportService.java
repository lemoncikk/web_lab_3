package lab4.service;

import lab4.model.*;
import lab4.repository.ReportRepository;
import lab4.repository.VersionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
public class ReportService {
    private final VersionRepository versions;
    private final ReportRepository reports;
    private final ComparisonService comparison;

    public ReportService(VersionRepository versions, ReportRepository reports, ComparisonService comparison) {
        this.reports = reports;
        this.versions = versions;
        this.comparison = comparison;
    }

    @Transactional
    public long compareAndSave(long userId, long versionAId, long versionBId, int r) {
        if (versionAId == versionBId) {
            throw new IllegalArgumentException("Версии должны различаться");
        }

        AreaParams a = versions.findParams(versionAId).orElseThrow(
                () -> new IllegalArgumentException("Не найдено версии А")
        );

        AreaParams b = versions.findParams(versionBId).orElseThrow(
                () -> new IllegalArgumentException("Не найдено версии B")
        );

        ComparisonResult res = comparison.compare(a, b, r);
        long reportId = reports.insert(userId, versionAId, versionBId, r, res);
        reports.insertPoints(reportId, res.changed());
        return reportId;
    }

    @Transactional(readOnly = true)
    public Optional<ReportDetails> find(long userId, long reportId) {
        return reports.findSummary(reportId, userId).map(s -> new ReportDetails(
                s,
                versions.findParams(s.versionAId()).orElseThrow(),
                versions.findParams(s.versionBId()).orElseThrow(),
                reports.findPoints(s.id())
        ));
    }

    @Transactional(readOnly = true)
    public List<ReportSummary> list(long userId) {
        return reports.findByUser(userId);
    }

    @Transactional(readOnly = true)
    public ReportStats stats(long userId) {
        return reports.stats(userId);
    }

    @Transactional
    public Optional<Instant> lastCleared(long userId) {
        return reports.lastCleared(userId);
    }

    @Transactional
    public void clear(long userId) {
        reports.deleteByUser(userId);
        reports.markCleared(userId);
    }
}
