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
}