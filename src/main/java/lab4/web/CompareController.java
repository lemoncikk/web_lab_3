package lab4.web;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lab4.model.CompareForm;
import lab4.model.VersionOption;
import lab4.repository.VersionRepository;
import lab4.service.ReportService;
import model.AuthUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
public class CompareController {
    private final VersionRepository versions;
    private final ReportService reports;

    public CompareController(VersionRepository versions, ReportService reports) {
        this.versions = versions;
        this.reports = reports;
    }

    @GetMapping("/compare")
    public String form(Model model) {
        model.addAttribute("form", new CompareForm());
        model.addAttribute("versions", versions.findOptions());
        return "compare";
    }

    @PostMapping("/compare")
    public String submit(@Valid @ModelAttribute("form") CompareForm form,
                         BindingResult errors, HttpSession session, Model model) {
        List<VersionOption> options = versions.findOptions();
        if (!errors.hasErrors()) {
            Set<Long> ids = options.stream().map(VersionOption::id).collect(Collectors.toSet());
            if (!ids.contains(form.getVersionA())) {
                errors.rejectValue("versionA", "unknown", "Такой версии нет");
            }

            if (!ids.contains(form.getVersionB())) {
                errors.rejectValue("versionB", "unknown", "Такой версии нет");
            }

            if (!errors.hasErrors() && form.getVersionA().equals(form.getVersionB())) {
                errors.rejectValue("versionB", "same", "Версии должны быть разными");
            }
        }

        if (errors.hasErrors()) {
            model.addAttribute("versions", options);
            return "compare";
        }
        AuthUser user = (AuthUser) session.getAttribute(AuthUser.SESSION_KEY);
        long id = reports.compareAndSave(user.getId(), form.getVersionA(), form.getVersionB(), form.getR());
        return "redirect:/lab4/reports/" + id;
    }
}
