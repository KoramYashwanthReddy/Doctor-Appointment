package com.yashwanth.doctor.dto;

import java.util.List;

public class PaginatedResponse<T> {

    private List<T> data;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;
    private boolean isLast;

    public PaginatedResponse(List<T> data,
                             int page,
                             int size,
                             long totalElements,
                             int totalPages,
                             boolean isLast) {
        this.data = data;
        this.page = page;
        this.size = size;
        this.totalElements = totalElements;
        this.totalPages = totalPages;
        this.isLast = isLast;
    }

    public List<T> getData() { return data; }
    public int getPage() { return page; }
    public int getSize() { return size; }
    public long getTotalElements() { return totalElements; }
    public int getTotalPages() { return totalPages; }
    public boolean isLast() { return isLast; }
}
