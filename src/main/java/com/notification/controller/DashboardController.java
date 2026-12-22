package com.notification.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.notification.dto.DashboardResponse;
import com.notification.service.DashboardService;
import com.notification.util.ApiResponse;
import com.notification.dto.TrackingResponse;
import java.util.List;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<DashboardResponse>> getSummary() {
        return ResponseEntity.ok(ApiResponse.ok("Dashboard summary", dashboardService.getSummary()));
    }

    @GetMapping("/pending")
    public ResponseEntity<ApiResponse<List<TrackingResponse>>> getPending() {
        return ResponseEntity.ok(ApiResponse.ok("Pending complaints", dashboardService.getPendingComplaints()));
    }

    @GetMapping("/resolved")
    public ResponseEntity<ApiResponse<List<TrackingResponse>>> getResolved() {
        return ResponseEntity.ok(ApiResponse.ok("Resolved complaints", dashboardService.getResolvedComplaints()));
    }

    @GetMapping("/escalated")
    public ResponseEntity<ApiResponse<List<TrackingResponse>>> getEscalated() {
        return ResponseEntity.ok(ApiResponse.ok("Escalated complaints", dashboardService.getEscalatedComplaints()));
    }

    @GetMapping("/recent")
    public ResponseEntity<ApiResponse<List<TrackingResponse>>> getRecent() {
        return ResponseEntity.ok(ApiResponse.ok("Recent complaints", dashboardService.getRecentComplaints()));
    }
}