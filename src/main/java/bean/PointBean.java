package bean;

import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import model.AuthUser;
import model.PointRequest;
import model.PointResult;
import service.PointService;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Named("pointBean")
@SessionScoped
public class PointBean implements Serializable {

    private static final int HISTORY_LIMIT = 100;   // TODO шаг 7: серверная пагинация
    private static final String HISTORY_ATTR = PointBean.class.getName() + ".history";

    @Inject
    private PointService service;

    private final PointRequest request = new PointRequest();

    public PointBean() {
        request.setX(0);
        request.setY(BigDecimal.ZERO);
        request.setR(1);
    }

    public PointRequest getRequest() { return request; }

    @SuppressWarnings("unchecked")
    public List<PointResult> getHistory() {
        Map<Object, Object> attrs = FacesContext.getCurrentInstance().getAttributes();
        List<PointResult> list = (List<PointResult>) attrs.get(HISTORY_ATTR);
        if (list == null) {
            list = service.recent(currentUser().getId(), HISTORY_LIMIT);
            attrs.put(HISTORY_ATTR, list);
        }
        return list;
    }

    public void check() {
        service.check(currentUser().getId(), request);
        invalidateHistory();
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Точка добавлена", null));
    }

    public void clear() {
        service.clear(currentUser().getId());
        invalidateHistory();
    }

    public String getHistoryJson() {
        List<PointResult> history = getHistory();
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < history.size(); i++) {
            PointResult p = history.get(i);
            sb.append(String.format("{\"x\":%s,\"y\":%s,\"r\":%s,\"hit\":%b}",
                    p.getX(), p.getY(), p.getR(), p.isHit()));
            if (i < history.size() - 1) sb.append(",");
        }
        sb.append("]");
        return sb.toString();
    }

    private void invalidateHistory() {
        FacesContext.getCurrentInstance().getAttributes().remove(HISTORY_ATTR);
    }

    private AuthUser currentUser() {
        return (AuthUser) FacesContext.getCurrentInstance().getExternalContext()
                .getSessionMap().get(AuthUser.SESSION_KEY);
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
            service.check(currentUser().getId(), p);
            invalidateHistory();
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