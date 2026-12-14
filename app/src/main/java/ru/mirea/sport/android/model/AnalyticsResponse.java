package ru.mirea.sport.android.model;

import java.util.List;

public class AnalyticsResponse {
    public long totalCount;
    public long activeCount;
    public long archivedCount;
    public long paidCount;
    public double averagePrice;
    public List<GroupCountDto> byFacility;
    public List<GroupCountDto> byStatus;
    public List<GroupCountDto> byPriority;
}