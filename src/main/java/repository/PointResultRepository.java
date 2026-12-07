package repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import model.*;

import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class PointResultRepository {

    @PersistenceContext(unitName = "lab3PU")
    private EntityManager em;
    private static final Map<String, String> SORT_MAP = Map.of(
            "x", "p.x",
            "y", "p.y",
            "r", "p.r",
            "time", "p.checkedAt",
            "hit", "p.hit"
    );

    public PointResult add(Long userId, AreaVersion version, double x, double y, double r, boolean hit) {
        PointResult result = new PointResult(em.getReference(User.class, userId), version, x, y, r, hit);
        em.persist(result);
        return result;
    }

    public List<PointResult> findRecentByUser(Long userId, int limit) {
        return em.createQuery(
                        "select p from PointResult p where p.user.id = :uid order by p.checkedAt desc, p.id desc",
                        PointResult.class)
                .setParameter("uid", userId)
                .setMaxResults(limit)
                .getResultList();
    }

    public int deleteByUser(Long userId) {
        return em.createQuery("delete from PointResult p where p.user.id = :uid")
                .setParameter("uid", userId)
                .executeUpdate();
    }

    public Long countByUser(Long userId) {
        return em.createQuery("select count(p.id) from PointResult p where p.user.id = :uid", Long.class)
                .setParameter("uid", userId)
                .getSingleResult();
    }

    public Long countByUserAndFilter(Long userId, PointFilter filter) {
        var q = em.createQuery("select count(p.id) from PointResult p where p.user.id = :uid " +
                        setFilerStr(filter), Long.class)
                .setParameter("uid", userId);

        setEmFilters(q, filter);
        return q.getSingleResult();
    }

    private String setFilerStr(PointFilter filter) {
        StringBuilder filters = new StringBuilder();
        if (filter.getFrom() != null) {
            filters.append("and (p.checkedAt >= :from) ");
        }

        if (filter.getUntil() != null) {
            filters.append("and (p.checkedAt <= :until) ");
        }

        if (filter.getPointHitFilter() != null && filter.getPointHitFilter() != PointHitFilter.ALL) {
            filters.append("and (p.hit = :hit) ");
        }

        if (filter.getAreaVersionId() != null) {
            filters.append("and (p.areaVersion.id = :version) ");
        }
        return filters.toString();
    }

    private void setEmFilters(jakarta.persistence.TypedQuery<?> q, PointFilter filter) {
        if (filter.getFrom() != null) {
            q.setParameter("from", filter.getFrom() == null ? null : filter.getFrom().atZone(ZoneId.systemDefault()).toInstant());
        }

        if (filter.getUntil() != null) {
            q.setParameter("until", filter.getUntil() == null ? null : filter.getUntil().atZone(ZoneId.systemDefault()).toInstant());
        }

        if (filter.getPointHitFilter() != null && filter.getPointHitFilter() != PointHitFilter.ALL) {
            q.setParameter("hit", filter.getPointHitFilter() == PointHitFilter.ALL ? null :
                    (filter.getPointHitFilter() == PointHitFilter.HIT));
        }

        if (filter.getAreaVersionId() != null) {
            q.setParameter("version", filter.getAreaVersionId());
        }
    }

    private String setSorting(PageRequest request) {
        if (request.getSortField() == null
                || request.getSortDir() == null
                || !SORT_MAP.containsKey(request.getSortField())) {
            return "p.checkedAt desc, p.id desc";
        }
        return SORT_MAP.getOrDefault(request.getSortField(), "p.checkedAt")
                + (request.getSortDir() == SortDir.ASC ? " asc, p.id asc" : " desc, p.id desc");

    }

    public List<PointResult> findPage(Long userId, PageRequest request) {
        return em.createQuery("select p from PointResult p where p.user.id = :uid order by " + setSorting(request), PointResult.class)
                .setParameter("uid", userId)
                .setFirstResult(request.getOffset())
                .setMaxResults(request.getPageSize()).getResultList();
    }
    public List<PointResult> findPageByFilter(Long userId, PageRequest request, PointFilter filter) {


        var q = em.createQuery("select p from PointResult p where p.user.id = :uid " +
                                setFilerStr(filter) +
                                " order by " + setSorting(request),
                PointResult.class)
                .setFirstResult(request.getOffset())
                .setMaxResults(request.getPageSize())
                .setParameter("uid", userId);

        setEmFilters(q, filter);
        return q.getResultList();
    }
}