package repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import model.AreaVersion;

import java.util.List;

@ApplicationScoped
public class AreaVersionRepository {

    @PersistenceContext(unitName = "lab3PU")
    private EntityManager em;

    public AreaVersion findLatest() {
        return em.createQuery("select v from AreaVersion v order by v.id desc", AreaVersion.class)
                .setMaxResults(1)
                .getSingleResult();
    }

    public List<AreaVersion> findAll() {
        return em.createQuery("select v from AreaVersion v order by v.id desc", AreaVersion.class)
                .getResultList();
    }

    public void add(AreaVersion v) {
        if (v != null) {
            em.persist(v);
        }
    }

    public List<AreaVersion> findAllWithAuthor() {
        return em.createQuery(
                "select v from AreaVersion v left join fetch v.publishedBy order by v.id desc",
                AreaVersion.class).getResultList();
    }

    public AreaVersion find(Long id) {
        return em.find(AreaVersion.class, id);
    }
}