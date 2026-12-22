package com.notification.service;

import com.notification.dto.DashboardResponse;

public interface DashboardService {

    DashboardResponse getSummary();

    java.util.List<com.notification.dto.TrackingResponse> getPendingComplaints();

    java.util.List<com.notification.dto.TrackingResponse> getResolvedComplaints();

    java.util.List<com.notification.dto.TrackingResponse> getEscalatedComplaints();

    java.util.List<com.notification.dto.TrackingResponse> getRecentComplaints();
}