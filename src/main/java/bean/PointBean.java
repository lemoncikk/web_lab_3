package bean;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import model.PointRequest;
import service.PointService;
import service.UserService;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Map;
import java.util.stream.Collectors;

@Named("pointBean")
@ViewScoped
public class PointBean implements Serializable {

    @Inject
    private UserService user;

    @Inject
    private PointService service;

    @Inject
    private HistoryBean history;

    private final PointRequest request = new PointRequest();

    public PointBean() {
        request.setX(0);
        request.setY(BigDecimal.ZERO);
        request.setR(1);
    }

    public PointRequest getRequest() { return request; }

    public void check() {
        service.check(user.currentUser().getId(), request);
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Точка добавлена", null));
    }

    public void clear() {
        service.check(user.currentUser().getId(), request, history.getFilter().getAreaVersionId());
    }

    public void checkFromCanvas() {
        FacesContext context = FacesContext.getCurrentInstance();
        Map<String, String> params = context.getExternalContext().getRequestParameterMap();

        PointRequest p = new PointRequest();
        try {
            p.setX(Integer.valueOf(params.getOrDefault("canvasX", "")));
            p.setY(new BigDecimal(params.getOrDefault("canvasY", "")));
            p.setR(Integer.valueOf(params.getOrDefault("canvasR", "")));
        } catch (NumberFormatException e) {
            addError(context, "Некорректные координаты");
            return;
        }

        try {
            service.check(user.currentUser().getId(), p, history.getFilter().getAreaVersionId());
        } catch (ConstraintViolationException e) {
            addError(context, e.getConstraintViolations().stream()
                    .map(ConstraintViolation::getMessage)
                    .collect(Collectors.joining("; ")));
        }
    }

    private void addError(FacesContext context, String message) {
        context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, message, null));
    }
}