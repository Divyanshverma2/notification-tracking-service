package com.notification.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.Authentication;

import com.notification.dto.TimelineResponse;
import com.notification.dto.TrackingEventRequest;
import com.notification.dto.TrackingResponse;
import com.notification.service.TrackingService;
import com.notification.service.DashboardService;
import com.notification.dto.DashboardResponse;
import com.notification.util.ApiResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/tracking")
@RequiredArgsConstructor
public class TrackingController {

    private final TrackingService trackingService;
    private final DashboardService dashboardService;

    @PostMapping("/events")
    public ResponseEntity<ApiResponse<TimelineResponse>> recordEvent(
            @Valid @RequestBody TrackingEventRequest request
    ) {
        TimelineResponse created = trackingService.recordEvent(
                request.getComplaintId(),
                request.getTrackingId(),
                request.getStatus(),
                request.getHeadline(),
                request.getDetails(),
                request.getDistrict(),
                request.getDepartmentName(),
                request.getUpdatedBy()
        );
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Tracking event recorded", created));
    }

    @GetMapping("/{trackingId}")
    public ResponseEntity<ApiResponse<TrackingResponse>> getTracking(@PathVariable("trackingId") String trackingId) {
        return ResponseEntity.ok(ApiResponse.ok("Tracking details", trackingService.getTrackingByTrackingId(trackingId)));
    }

    @GetMapping("/complaint/{complaintId}/timeline")
    public ResponseEntity<ApiResponse<List<TimelineResponse>>> getTimeline(@PathVariable("complaintId") Long complaintId) {
        return ResponseEntity.ok(ApiResponse.ok("Complaint timeline", trackingService.getTimelineByComplaintId(complaintId)));
    }

    @GetMapping("/complaint/{complaintId}")
    public ResponseEntity<ApiResponse<TrackingResponse>> getByComplaint(@PathVariable Long complaintId) {
        return ResponseEntity.ok(ApiResponse.ok("Complaint tracking",
                trackingService.getTrackingByComplaintId(complaintId)));
    }

    @GetMapping("/complaint/{complaintId}/history")
    public ResponseEntity<ApiResponse<List<TimelineResponse>>> getHistory(@PathVariable Long complaintId) {
        return getTimeline(complaintId);
    }

    @GetMapping("/complaint/{complaintId}/progress")
    public ResponseEntity<ApiResponse<TrackingResponse>> getProgress(@PathVariable Long complaintId) {
        return ResponseEntity.ok(ApiResponse.ok("Complaint progress",
                trackingService.getProgressByComplaintId(complaintId)));
    }

    @GetMapping("/my-complaints")
    public ResponseEntity<ApiResponse<List<TrackingResponse>>> getMyComplaints(Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.ok("Own complaints",
                trackingService.getMyComplaints(authentication.getName())));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<List<TrackingResponse>>> getByStatus(@PathVariable String status) {
        return ResponseEntity.ok(ApiResponse.ok("Complaints by status",
                trackingService.getTrackingByStatus(status)));
    }

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<DashboardResponse>> citizenDashboard() {
        return ResponseEntity.ok(ApiResponse.ok("Citizen dashboard", dashboardService.getSummary()));
    }

    @GetMapping("/admin/dashboard")
    public ResponseEntity<ApiResponse<DashboardResponse>> adminDashboard() {
        return ResponseEntity.ok(ApiResponse.ok("Admin dashboard", dashboardService.getSummary()));
    }

    @PostMapping("/complaint/{complaintId}/update")
    public ResponseEntity<ApiResponse<TimelineResponse>> addUpdate(
            @PathVariable Long complaintId,
            @Valid @RequestBody TrackingEventRequest request) {
        request.setComplaintId(complaintId);
        TimelineResponse update = trackingService.recordEvent(
                complaintId, request.getTrackingId(), request.getStatus(), request.getHeadline(),
                request.getDetails(), request.getDistrict(), request.getDepartmentName(), request.getUpdatedBy());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Tracking update added", update));
    }
}