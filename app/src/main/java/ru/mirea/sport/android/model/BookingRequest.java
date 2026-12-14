package ru.mirea.sport.android.model;

public class BookingRequest {
    public String facilityId;
    public String clientName;
    public String clientPhone;
    public String startTime;
    public String endTime;
    public String status;
    public boolean isPaid;
    public String priorityLevel;
    public Long version;

    public BookingRequest() {}

    public BookingRequest(String facilityId, String clientName, String clientPhone,
                          String startTime, String endTime, String status,
                          boolean isPaid, String priorityLevel, Long version) {
        this.facilityId = facilityId;
        this.clientName = clientName;
        this.clientPhone = clientPhone;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
        this.isPaid = isPaid;
        this.priorityLevel = priorityLevel;
        this.version = version;
    }
}