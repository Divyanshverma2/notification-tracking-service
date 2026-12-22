package com.notification.event;

import java.time.LocalDateTime;

public final class ComplaintStatusChangedEvent {

    private final Long complaintId;
    private final String trackingId;
    private final String status;
    private final String headline;
    private final String details;
    private final String district;
    private final String departmentName;
    private final String updatedBy;
    private final String recipientEmail;
    private final String recipientPhone;
    private final LocalDateTime occurredAt;

    public ComplaintStatusChangedEvent(
            Long complaintId,
            String trackingId,
            String status,
            String headline,
            String details,
            String district,
            String departmentName,
            String updatedBy,
            String recipientEmail,
            String recipientPhone,
            LocalDateTime occurredAt
    ) {
        this.complaintId = complaintId;
        this.trackingId = trackingId;
        this.status = status;
        this.headline = headline;
        this.details = details;
        this.district = district;
        this.departmentName = departmentName;
        this.updatedBy = updatedBy;
        this.recipientEmail = recipientEmail;
        this.recipientPhone = recipientPhone;
        this.occurredAt = occurredAt;
    }

    public Long complaintId() {
        return complaintId;
    }

    public String trackingId() {
        return trackingId;
    }

    public String status() {
        return status;
    }

    public String headline() {
        return headline;
    }

    public String details() {
        return details;
    }

    public String district() {
        return district;
    }

    public String departmentName() {
        return departmentName;
    }

    public String updatedBy() {
        return updatedBy;
    }

    public String recipientEmail() {
        return recipientEmail;
    }

    public String recipientPhone() {
        return recipientPhone;
    }

    public LocalDateTime occurredAt() {
        return occurredAt;
    }
}
