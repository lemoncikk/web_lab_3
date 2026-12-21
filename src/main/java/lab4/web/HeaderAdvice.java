package lab4.web;

import jakarta.servlet.http.HttpSession;
import model.AuthUser;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class HeaderAdvice {

    @ModelAttribute("currentUser")
    public AuthUser currentUser(HttpSession session) {
        return (AuthUser) session.getAttribute(AuthUser.SESSION_KEY);
    }
}
