package bean;

import jakarta.annotation.PostConstruct;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.json.Json;
import model.*;
import service.AreaService;
import service.PointService;
import service.UserService;

import java.io.Serializable;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Named("historyBean")
@ViewScoped
public class HistoryBean implements Serializable {


    private static final Set<String> SORTBLE = Set.of("x", "y", "r", "time", "hit");
    private static final int HISTORY_LIMIT = 100;
    private static final String HISTORY_ATTR = HistoryBean.class.getName() + ".history";
    private static final String HISTORY_PAGE_ATTR = HistoryBean.class.getName() + ".historyPage";

    private final PointFilter filter = new PointFilter();

    @Inject
    private PointService point;

    @Inject
    private UserService user;

    @Inject
    private AreaService area;
    private final PageRequest request = new PageRequest();

    @PostConstruct
    public void init() {
        filter.setAreaVersionId(area.getShape(null).getId());
    }

    @SuppressWarnings("unchecked")
    public List<PointResult> getHistory() {
        Map<Object, Object> attrs = FacesContext.getCurrentInstance().getAttributes();
        List<PointResult> list = (List<PointResult>) attrs.get(HISTORY_ATTR);
        if (list == null) {
            list = point.recent(user.currentUser().getId(), HISTORY_LIMIT);
            attrs.put(HISTORY_ATTR, list);
        }
        return list;
    }

    public String getHistoryJson() {
        List<PointResult> history = getPage().getPointResults();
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

    public PageResult getPage() {
        Map<Object, Object> attrs = FacesContext.getCurrentInstance().getAttributes();
        PageResult page = (PageResult) attrs.get(HISTORY_PAGE_ATTR);
        if (page == null) {
            page = point.getPageFiltered(user.currentUser().getId(), request, filter);
            attrs.put(HISTORY_PAGE_ATTR, page);
        }
        return page;
    }

    public void nextPage() {
        invalidateHistory();
        request.setIndex(request.getIndex() + 1);
    }

    public void prevPage() {
        invalidateHistory();
        request.setIndex(Math.max(request.getIndex() - 1, 0));
    }

    private void invalidateHistory() {
        FacesContext.getCurrentInstance().getAttributes().remove(HISTORY_ATTR);
        FacesContext.getCurrentInstance().getAttributes().remove(HISTORY_PAGE_ATTR);
    }

    public PointFilter getFilter() {
        return filter;
    }

    public void applyFilter() {
        invalidateHistory();
        request.setIndex(0);
    }

    public void clearFilter() {
        invalidateHistory();
        request.setIndex(0);
        filter.clear();
    }

    public PageRequest getRequest() {
        return request;
    }

    public List<AreaVersion> getVersions() {
        return area.allVersions();
    }

    public void sortBy(String field) {
        if (!SORTBLE.contains(field)) return;
        if (field.equals(request.getSortField())) {
            request.setSortDir(SortDir.ASC.equals(request.getSortDir()) ? SortDir.DESC : SortDir.ASC);
        } else {
            request.setSortField(field);
            request.setSortDir(SortDir.ASC);
        }
        request.setIndex(0);
        invalidateHistory();
    }

    public boolean isSortedBy(String field) {
        return field.equals(request.getSortField());
    }

    public boolean isSortAsc(String field) {
        return request.getSortDir().equals(SortDir.ASC) && isSortedBy(field);
    }

    public boolean isSortDesc(String field) {
        return request.getSortDir().equals(SortDir.DESC) && isSortedBy(field);
    }

    public String getAreaJson() {
        VersionRow v = area.getShape(filter.getAreaVersionId());
        return Json.createObjectBuilder()
                .add("id", v.getId())
                .add("offsetX", v.getOffsetX())
                .add("offsetY", v.getOffsetY())
                .add("rotationDeg", v.getRotationDeg())
                .build().toString();
    }
}
