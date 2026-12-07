package model;

import java.io.Serializable;
import java.util.List;

public class PageResult implements Serializable {
    private static final int MAX_PAGE_SIZE = 100;
    private static final int MIN_PAGE_SIZE = 1;

    private final List<PointResult> pointResults;
    private final int index;
    private final int pageSize;
    private final int size;
    private final Long resultCount;


    public PageResult(List<PointResult> results, int index, Long resultCount, int pageSize) throws RuntimeException {
        // TODO if (results.size() > MAX_PAGE_SIZE || pageSize > MAX_PAGE_SIZE) throw new SomeException
        pointResults = results;
        this.index = index;
        this.size = results.size();
        this.resultCount = resultCount;
        this.pageSize = pageSize;
    }

    public int getOffset() {
        return index * pageSize;
    }

    public int getIndex() {
        return index;
    }

    public int getSize() {
        return size;
    }

    public int getPageSize() {
        return pageSize;
    }

    public boolean hasNext() {
        return resultCount > getOffset() + size;
    }

    public Long getResultCount() {
        return resultCount;
    }

    public Long getPageCount() {
        Long count = resultCount / pageSize;
        return (resultCount % pageSize) == 0 ? count : count + 1;
    }

    public static int getMaxSize() {
        return MAX_PAGE_SIZE;
    }

    public static int getMinPageSize() {
        return MIN_PAGE_SIZE;
    }

    public List<PointResult> getPointResults() {
        return List.copyOf(pointResults);
    }
}
