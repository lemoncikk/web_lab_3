package lab4.web;

import jakarta.servlet.http.HttpSession;
import lab4.model.ReportDetails;
import lab4.repository.ReportRepository;
import lab4.service.ReportService;
import model.AuthUser;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class DevController {
    private final ReportService reports;

    public DevController(ReportService reports) {
        this.reports = reports;
    }

    @ResponseBody
    @GetMapping("/dev/compare")
    public String compare(@RequestParam long a, @RequestParam long b, @RequestParam int r, HttpSession session) {
        AuthUser user = (AuthUser) session.getAttribute(AuthUser.SESSION_KEY);
        long id = reports.compareAndSave(user.getId(), a, b, r);
        ReportDetails d = reports.find(user.getId(), id).orElseThrow();
        return d.summary() + "\nchanged= " + d.changed().size();
    }

    @ResponseBody
    @GetMapping("/dev/stats")
    public String stats(HttpSession session) {
        AuthUser user = (AuthUser) session.getAttribute(AuthUser.SESSION_KEY);
        return reports.stats(user.getId()) + " cleared = " + reports.lastCleared(user.getId());
    }

    @ResponseBody
    @GetMapping("/dev/clear")
    public String clear(HttpSession session) {
        AuthUser user = (AuthUser) session.getAttribute(AuthUser.SESSION_KEY);
        reports.clear(user.getId());
        return "ok";
    }
}
