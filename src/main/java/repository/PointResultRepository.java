package repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import model.AreaVersion;
import model.PointResult;
import model.User;

import java.util.List;

@ApplicationScoped
public class PointResultRepository {

    @PersistenceContext(unitName = "lab3PU")
    private EntityManager em;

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
}