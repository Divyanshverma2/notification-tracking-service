package com.notification.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TrackingEventRequest {

    @NotNull
    private Long complaintId;

    @NotBlank
    private String trackingId;

    @NotBlank
    private String status;

    @NotBlank
    private String headline;

    private String details;
    private String district;
    private String departmentName;
    private String updatedBy;
}
