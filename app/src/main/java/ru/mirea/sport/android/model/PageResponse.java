package ru.mirea.sport.android.model;

import java.util.List;

public class PageResponse<T> {
    public List<T> content;
    public int totalPages;
    public int totalElements;
}