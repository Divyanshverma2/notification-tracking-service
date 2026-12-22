package com.notification.dto;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TrackingResponse {

    private String trackingId;
    private Long complaintId;
    private String currentStatus;
    private String district;
    private String departmentName;
    private LocalDateTime lastUpdated;
    private List<TimelineResponse> timeline;
}