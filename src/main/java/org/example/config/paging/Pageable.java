package org.example.config.paging;

public class Pageable {
    private final int pageNumber;
    private final int pageSize;

    public Pageable(int pageNumber, int pageSize) {
        if (pageNumber <= 0) {
            throw new IllegalArgumentException("Page number must be positive.");
        }
        if (pageSize <= 0) {
            throw new IllegalArgumentException("Page size must be positive.");
        }
        this.pageNumber = pageNumber;
        this.pageSize = pageSize;
    }

    public int getPageNumber() {
        return pageNumber;
    }

    public int getPageSize() {
        return pageSize;
    }

    /** Calculează OFFSET-ul necesar pentru interogarea SQL. */
    public int getOffset() {
        return (pageNumber - 1) * pageSize;
    }
}