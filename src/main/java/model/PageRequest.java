package model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import java.io.Serializable;

public class PageRequest implements Serializable {

    @Min(1)
    @Max(150)
    private int pageSize = 10;

    @Min(0)
    private int index = 0;

    private String sortField = "time";
    private SortDir sortDir = SortDir.DESC;

    public int getIndex() {
        return index;
    }

    public int getOffset() {
        return pageSize * index;
    }

    public int getPageSize() {
        return pageSize;
    }

    public String getSortField() {
        return sortField;
    }

    public SortDir getSortDir() {
        return sortDir;
    }

    public void setIndex(int index) {
        this.index = index;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }

    public void setSortField(String sortField) {
        this.sortField = sortField;
    }

    public void setSortDir(SortDir sortDir) {
        this.sortDir = sortDir;
    }
}
