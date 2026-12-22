package com.notification.service;

import java.util.List;

import com.notification.dto.TimelineResponse;
import com.notification.dto.TrackingResponse;

public interface TrackingService {

    TimelineResponse recordEvent(
            Long complaintId,
            String trackingId,
            String status,
            String headline,
            String details,
            String district,
            String departmentName,
            String updatedBy
    );

    TrackingResponse getTrackingByTrackingId(String trackingId);

    List<TimelineResponse> getTimelineByComplaintId(Long complaintId);

    TrackingResponse getTrackingByComplaintId(Long complaintId);

    List<TrackingResponse> getMyComplaints(String userKey);

    List<TrackingResponse> getTrackingByStatus(String status);

    TrackingResponse getProgressByComplaintId(Long complaintId);
}