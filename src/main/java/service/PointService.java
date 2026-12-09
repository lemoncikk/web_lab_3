package service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import model.*;
import repository.AreaVersionRepository;
import repository.PointResultRepository;
import repository.UserRepository;

import java.util.ArrayList;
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

    @Inject
    private UserService users;

    @Inject
    private Event<PointsChangedEvent> events;

    @Transactional
    public PointResult check(Long userId, PointRequest request) {
        return check(userId, request, null);
    }

    @Transactional
    public PointResult check(Long userId, PointRequest request, Long versionId) {
        Set<ConstraintViolation<PointRequest>> violations = validator.validate(request);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }

        double x = request.getX();
        double y = request.getY().doubleValue();
        double r = request.getR();

        AreaVersion version = versionId == null ? versions.findLatest() : versions.find(versionId);
        if (version == null) {
            throw new IllegalArgumentException("Версия области не найдена");
        }
        boolean hit = HitChecker.isHit(x, y, r,
                version.getOffsetX(), version.getOffsetY(), version.getRotationDeg());
        PointResult saved = points.add(userId, version, x, y, r, hit);
        events.fire(new PointsChangedEvent(userId));
        return saved;
    }

    @Transactional
    public List<PointResult> recent(Long userId, int limit) {
        return points.findRecentByUser(userId, limit);
    }

    @Transactional
    public void clear(Long userId) {
        points.deleteByUser(userId);
        events.fire(new PointsChangedEvent(userId));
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

    @Transactional
    public List<PointOutcome> saveBatch(Long userId, List<PointRequest> requests) {
        AreaVersion version = areaVersionRepository.findLatest();   // один раз на весь пакет
        List<PointOutcome> out = new ArrayList<>(requests.size());
        for (PointRequest rq : requests) {
            double x = rq.getX();
            double y = rq.getY().doubleValue();
            double r = rq.getR();
            boolean hit = HitChecker.isHit(x, y, r,
                    version.getOffsetX(), version.getOffsetY(), version.getRotationDeg());
            points.add(userId, version, x, y, r, hit);
            out.add(new PointOutcome(x, y, r, hit));
        }
        events.fire(new PointsChangedEvent(userId));
        return out;
    }
}