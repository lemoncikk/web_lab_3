package service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import model.*;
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

    @Inject
    private AreaVersionRepository areaVersionRepository;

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
        boolean hit = HitChecker.isHit(x, y, r,
                version.getOffsetX(), version.getOffsetY(), version.getRotationDeg());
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

    @Transactional
    public PageResult getPage(Long userId, PageRequest pq) {
        validatePageRequest(pq);
        Long count = points.countByUser(userId);

        setPageIndex(count, pq);
        return new PageResult(points.findPage(userId, pq), pq.getIndex(), count, pq.getPageSize());
    }

    @Transactional
    public PageResult getPageFiltered(Long userId, PageRequest pq, PointFilter pf) {
        validatePageRequest(pq);
        Long count = points.countByUserAndFilter(userId, pf);

        setPageIndex(count, pq);
        return new PageResult(points.findPageByFilter(userId, pq, pf), pq.getIndex(), count, pq.getPageSize());

    }
    private void setPageIndex(Long count, PageRequest pq) {
        if ((long) pq.getIndex() * pq.getPageSize() >= count) {
            int index = Math.toIntExact(count / pq.getPageSize());
            index = (count % pq.getPageSize()) == 0 ? index - 1 : index;
            pq.setIndex(index);
        }

        if (count == 0) {
            pq.setIndex(0);
        }
    }

    private void validatePageRequest(PageRequest pq) throws ConstraintViolationException {
        Set<ConstraintViolation<PageRequest>> violations = validator.validate(pq);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }
    }
}