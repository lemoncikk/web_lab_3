package lab4.web;

import jakarta.servlet.http.HttpSession;
import lab4.model.ReportSummary;
import lab4.service.ReportService;
import model.AuthUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import javax.xml.crypto.Data;

@Controller
public class ReportsController {
    public record ReportRow(long id, long versionAId, long versionBId,
                            int r, String createdAt) {
        static ReportRow of(ReportSummary s) {
            return new ReportRow(s.id(), s.versionAId(), s.versionBId(), s.r(),
                    DateFmt.format(s.createdAt()));
        }
    }

    private final ReportService reports;

    public ReportsController(ReportService reports) {
        this.reports = reports;
    }

    @GetMapping("/reports")
    public String list(HttpSession session, Model model) {
        var user = (AuthUser) session.getAttribute(AuthUser.SESSION_KEY);
        model.addAttribute("rows", reports.list(user.getId()).stream().map(ReportRow::of).toList());
        model.addAttribute("stats", reports.stats(user.getId()));
        model.addAttribute("lastCleared", reports.lastCleared(user.getId()).map(DateFmt::format).orElse(null));
        return "reports";
    }

    @PostMapping("/reports/clear")
    public String clear(HttpSession session) {
        var user = (AuthUser) session.getAttribute(AuthUser.SESSION_KEY);
        reports.clear(user.getId());
        return "redirect:/lab4/reports";
    }
}
