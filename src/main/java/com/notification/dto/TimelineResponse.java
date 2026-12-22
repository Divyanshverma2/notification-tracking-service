package com.notification.dto;

import java.time.LocalDateTime;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TimelineResponse {

    private Long id;
    private Long complaintId;
    private String trackingId;
    private String status;
    private String headline;
    private String details;
    private String district;
    private String departmentName;
    private String updatedBy;
    private LocalDateTime eventTimestamp;
}