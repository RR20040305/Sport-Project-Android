package ru.mirea.sport.android.model;

import java.util.List;

public class BulkRequest {
    public List<String> ids;
    public String action;
    public String statusValue;
    public String tagValue;

    public BulkRequest(List<String> ids, String action, String statusValue, String tagValue) {
        this.ids = ids;
        this.action = action;
        this.statusValue = statusValue;
        this.tagValue = tagValue;
    }
}