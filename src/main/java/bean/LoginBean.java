package bean;

import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpServletRequest;
import model.AuthUser;
import model.User;
import service.UserService;

import java.util.Optional;

@Named("loginBean")
@RequestScoped
public class LoginBean {

    @Inject
    private UserService users;

    private String username;
    private String password;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String login() {
        FacesContext context = FacesContext.getCurrentInstance();
        Optional<User> user = users.authenticate(username.trim(), password);
        if (user.isEmpty()) {
            context.addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Неверный логин или пароль", null));
            return null;
        }

        ExternalContext external = context.getExternalContext();
        HttpServletRequest request = (HttpServletRequest) external.getRequest();
        request.getSession(true);
        request.changeSessionId();   // защита от session fixation
        User u = user.get();
        external.getSessionMap().put(AuthUser.SESSION_KEY,
                new AuthUser(u.getId(), u.getUsername(), u.getRole()));
        return "index?faces-redirect=true";
    }

    public String logout() {
        FacesContext.getCurrentInstance().getExternalContext().invalidateSession();
        return "login?faces-redirect=true";
    }
}