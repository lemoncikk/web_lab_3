package bean;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.persistence.OptimisticLockException;
import jakarta.validation.ConstraintViolationException;
import model.DraftRequest;
import model.DraftView;
import model.Role;
import model.VersionRow;
import service.AreaService;
import service.DraftConflictException;
import service.UserService;

import java.io.Serializable;
import java.util.List;

@Named("areaAdminBean")
@ViewScoped
public class AreaAdminBean implements Serializable {

    @Inject
    private AreaService areaService;
    @Inject
    private UserService users;

    private DraftView draft;
    private DraftRequest form = new DraftRequest();
    private boolean conflict;
    private Long actualVersion;

    private List<VersionRow> versions;

    @PostConstruct
    public void init() {
        reload();
    }

    public void reload() {
        draft = areaService.getDraftView();
        form.setOffsetX(draft.getOffsetX());
        form.setOffsetY(draft.getOffsetY());
        form.setRotationDeg(draft.getRotationDeg());
        conflict = false;
        actualVersion = null;
        versions = areaService.getVersionRows();
    }

    public void save() {
        form.setExpectedVersion(draft.getVersion());
        try {
            areaService.updateDraft(form, users.currentUser().getId());
        } catch (DraftConflictException e) {
            markConflict(e.getCurrentVersion());
            return;
        } catch (ConstraintViolationException e) {
            e.getConstraintViolations().forEach(v -> addMessage(FacesMessage.SEVERITY_ERROR, v.getMessage()));
            return;
        } catch (RuntimeException e) {
            if (isOptimisticLock(e)) {
                markConflict(null);
                return;
            }
            throw e;
        }
        reload();
        addMessage(FacesMessage.SEVERITY_INFO, "Черновик сохранён, версия " + draft.getVersion());
    }

    private void markConflict(Long currentVersion) {
        conflict = true;
        actualVersion = currentVersion;
        addMessage(FacesMessage.SEVERITY_ERROR,
                "Черновик уже изменён в другой вкладке или другим администратором. Ваши значения не сохранены.");
    }

    private static boolean isOptimisticLock(Throwable t) {
        for (; t != null; t = t.getCause()) {
            if (t instanceof OptimisticLockException) {
                return true;
            }
        }
        return false;
    }

    private static void addMessage(FacesMessage.Severity severity, String text) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(severity, text, null));
    }

    public DraftView getDraft() { return draft; }
    public DraftRequest getForm() { return form; }
    public boolean isConflict() { return conflict; }
    public Long getActualVersion() { return actualVersion; }

    public void publish() {
        try {
            areaService.publish(draft.getVersion(), users.currentUser().getId());
        } catch (DraftConflictException e) {
            markConflict(e.getCurrentVersion());
            return;
        }
        reload();
        addMessage(FacesMessage.SEVERITY_INFO, "Версия опубликована");
    }

    public List<VersionRow> getVersions() { return versions; }

}