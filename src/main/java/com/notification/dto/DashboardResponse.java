package com.notification.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DashboardResponse {

    private long totalTrackedComplaints;
    private long totalTimelineEvents;
    private long resolvedCount;
    private long escalatedCount;
    private long totalNotifications;
    private long sentNotifications;
    private long failedNotifications;
    private long pendingCount;
    private long recentCount;
}