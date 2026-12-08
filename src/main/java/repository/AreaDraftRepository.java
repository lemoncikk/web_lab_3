package repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import model.AreaDraft;

@ApplicationScoped
public class AreaDraftRepository {

    @PersistenceContext(unitName = "lab3PU")
    private EntityManager em;

    public AreaDraft find(Long id) {
        return em.find(AreaDraft.class, id);
    }
}
