package com.launchpad.dto;

import java.time.LocalDate;

public class AppFilterRequest {

    private String search;
    private Long categoryId;
    private Long sourceId;
    private LocalDate dateFrom;
    private LocalDate dateTo;
    private String sort = "launchDate";
    private String direction = "desc";
    private int page = 0;
    private int size = 20;

    public String getSearch() { return search; }
    public void setSearch(String search) { this.search = search; }

    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }

    public Long getSourceId() { return sourceId; }
    public void setSourceId(Long sourceId) { this.sourceId = sourceId; }

    public LocalDate getDateFrom() { return dateFrom; }
    public void setDateFrom(LocalDate dateFrom) { this.dateFrom = dateFrom; }

    public LocalDate getDateTo() { return dateTo; }
    public void setDateTo(LocalDate dateTo) { this.dateTo = dateTo; }

    public String getSort() { return sort; }
    public void setSort(String sort) { this.sort = sort; }

    public String getDirection() { return direction; }
    public void setDirection(String direction) { this.direction = direction; }

    public int getPage() { return page; }
    public void setPage(int page) { this.page = page; }

    public int getSize() { return size; }
    public void setSize(int size) { this.size = size; }
}
