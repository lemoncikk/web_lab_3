package lab4.web;

import jakarta.servlet.http.HttpSession;
import lab4.repository.VersionRepository;
import model.AuthUser;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PingController {

    private final JdbcTemplate jdbc;
    private final VersionRepository verRep;

    public PingController(JdbcTemplate jdbc, VersionRepository verRep) {
        this.jdbc = jdbc;
        this.verRep = verRep;
    }

    @GetMapping("/ping")
    public String ping(HttpSession session, Model model) {
        AuthUser user = (AuthUser) session.getAttribute(AuthUser.SESSION_KEY);
        model.addAttribute("username", user.getUsername());
        model.addAttribute("versions",
                jdbc.queryForObject("select count(*) from area_version", Integer.class));
        model.addAttribute("versionOptions", verRep.findOptions());
        return "ping";
    }
}
