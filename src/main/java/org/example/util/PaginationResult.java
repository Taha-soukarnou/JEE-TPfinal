package org.example.util;

import java.util.List;

public class PaginationResult<T> {
    private List<T> items;
    private int currentPage;
    private int pageSize;
    private long totalItems;

    public PaginationResult(List<T> items, int currentPage, int pageSize, long totalItems) {
        this.items = items;
        this.currentPage = currentPage;
        this.pageSize = pageSize;
        this.totalItems = totalItems;
    }

    public List<T> getItems() { return this.items; }
    public int getCurrentPage() { return this.currentPage; }
    public int getPageSize() { return this.pageSize; }
    public long getTotalItems() { return this.totalItems; }

    public int getTotalPages() {
        double ratio = (double) this.totalItems / this.pageSize;
        return (int) Math.ceil(ratio);
    }

    public boolean hasNext() {
        return getTotalPages() >= this.currentPage ? this.currentPage != getTotalPages() : false;
    }

    public boolean hasPrevious() {
        return 1 < this.currentPage;
    }
}