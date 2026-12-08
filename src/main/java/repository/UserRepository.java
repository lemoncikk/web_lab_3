package repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import model.User;

@ApplicationScoped
public class UserRepository {
    @PersistenceContext(unitName = "lab3PU")
    private EntityManager em;

    public User getReference(Long userId) {
        return em.getReference(User.class, userId);
    }
}
