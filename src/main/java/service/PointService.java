package service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import model.AreaVersion;
import model.PointRequest;
import model.PointResult;
import repository.AreaVersionRepository;
import repository.PointResultRepository;

import java.util.List;
import java.util.Set;

@ApplicationScoped
public class PointService {

    @Inject
    private PointResultRepository points;

    @Inject
    private AreaVersionRepository versions;

    @Inject
    private Validator validator;

    @Transactional
    public PointResult check(Long userId, PointRequest request) {
        Set<ConstraintViolation<PointRequest>> violations = validator.validate(request);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }

        double x = request.getX();
        double y = request.getY().doubleValue();
        double r = request.getR();

        AreaVersion version = versions.findLatest();
        boolean hit = HitChecker.isHit(x, y, r);
        return points.add(userId, version, x, y, r, hit);
    }

    @Transactional
    public List<PointResult> recent(Long userId, int limit) {
        return points.findRecentByUser(userId, limit);
    }

    @Transactional
    public void clear(Long userId) {
        points.deleteByUser(userId);
    }
}