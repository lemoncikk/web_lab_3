package service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.faces.context.FacesContext;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import model.AuthUser;
import model.Role;
import model.User;

import java.util.Optional;

@ApplicationScoped
public class UserService {

    public static final String ADMIN_USERNAME = "admin";

    // для выравнивания времени ответа, когда пользователя не существует
    private static final String DUMMY_HASH = PasswordHasher.hash("dummy-password");

    @PersistenceContext(unitName = "lab3PU")
    private EntityManager em;

    @Transactional
    public User register(String username, String password) {
        if (findByUsername(username).isPresent()) {
            throw new UserAlreadyExistsException(username);
        }
        User user = new User(username, PasswordHasher.hash(password), Role.USER);
        em.persist(user);
        return user;
    }

    @Transactional
    public Optional<User> authenticate(String username, String password) {
        Optional<User> found = findByUsername(username);
        String hash = found.map(User::getPasswordHash).orElse(DUMMY_HASH);
        boolean ok = PasswordHasher.verify(password, hash);
        return ok ? found : Optional.empty();
    }

    @Transactional
    public Optional<User> findByUsername(String username) {
        return em.createQuery("select u from User u where u.username = :name", User.class)
                .setParameter("name", username)
                .getResultStream()
                .findFirst();
    }

    @Transactional
    public Optional<User> findById(Long id) {
        return Optional.ofNullable(em.find(User.class, id));
    }

    @Transactional
    public void ensureAdmin(String password) {
        if (findByUsername(ADMIN_USERNAME).isEmpty()) {
            em.persist(new User(ADMIN_USERNAME, PasswordHasher.hash(password), Role.ADMIN));
        }
    }

    public User getReference(Long userId) {
        return em.getReference(User.class, userId);
    }

    public static class UserAlreadyExistsException extends RuntimeException {
        public UserAlreadyExistsException(String username) {
            super("Пользователь уже существует: " + username);
        }
    }

    public AuthUser currentUser() {
        return (AuthUser) FacesContext.getCurrentInstance().getExternalContext()
                .getSessionMap().get(AuthUser.SESSION_KEY);
    }
}