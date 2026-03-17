package org.example.config.paging;

import java.util.List;

public class Page<T> {
    private final List<T> content;
    private final int totalCount;
    private final int pageNumber;
    private final int pageSize;

    public Page(List<T> content, int totalCount, int pageNumber, int pageSize) {
        this.content = content;
        this.totalCount = totalCount;
        this.pageNumber = pageNumber;
        this.pageSize = pageSize;
    }

    public List<T> getContent() {
        return content;
    }

    public int getTotalCount() {
        return totalCount;
    }

    public int getPageNumber() {
        return pageNumber;
    }

    public int getTotalPages() {
        if (totalCount == 0) return 1;
        return (int) Math.ceil((double) totalCount / pageSize);
    }

    public boolean hasNext() {
        return pageNumber < getTotalPages();
    }

    public boolean hasPrevious() {
        return pageNumber > 1;
    }
}