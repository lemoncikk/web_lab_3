package lab4.web;

import jakarta.servlet.http.HttpSession;
import lab4.repository.ReportRepository;
import lab4.service.ReportService;
import model.AuthUser;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class ReportController {
    private final ReportService reports;

    public ReportController(ReportService reports) {
        this.reports = reports;
    }

    @GetMapping("/reports/{id}")
    public String view(@PathVariable long id, HttpSession session, Model model) {
        AuthUser user = (AuthUser) session.getAttribute(AuthUser.SESSION_KEY);
        var details = reports.find(user.getId(), id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        model.addAttribute("report", details);
        model.addAttribute("graph", GraphView.of(details));
        return "report";
    }
}
