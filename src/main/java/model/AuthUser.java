package model;

import java.io.Serializable;
import java.security.SecureRandom;
import java.util.Base64;

public class AuthUser implements Serializable {

    public static final String SESSION_KEY = "authUser";

    private static final SecureRandom RANDOM = new SecureRandom();

    private final Long id;
    private final String username;
    private final Role role;
    private final String csrfToken;

    public AuthUser(Long id, String username, Role role) {
        this.id = id;
        this.username = username;
        this.role = role;
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        this.csrfToken = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public Role getRole() { return role; }
    public boolean isAdmin() { return role == Role.ADMIN; }
    public String getCsrfToken() { return csrfToken; }
}