package repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import model.IdempotencyKey;

import java.util.Optional;

@ApplicationScoped
public class IdempotencyRepository {

    @PersistenceContext(unitName = "lab3PU")
    private EntityManager em;

    public Optional<IdempotencyKey> find(Long userId, String key) {
        return Optional.ofNullable(em.find(IdempotencyKey.class, new IdempotencyKey.Pk(userId, key)));
    }

    public void add(IdempotencyKey k) {
        em.persist(k);
        em.flush();
    }
}