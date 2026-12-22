package com.notification.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.notification.dto.DashboardResponse;
import com.notification.dto.TrackingResponse;
import com.notification.dto.TimelineResponse;
import com.notification.entity.TrackingHistory;
import com.notification.enums.NotificationStatus;
import com.notification.repository.NotificationRepository;
import com.notification.repository.TrackingRepository;
import com.notification.service.DashboardService;

import lombok.RequiredArgsConstructor;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final TrackingRepository trackingRepository;
    private final NotificationRepository notificationRepository;

    @Override
    @Transactional(readOnly = true)
    public DashboardResponse getSummary() {
        long totalEvents = trackingRepository.count();
        long distinctComplaints = trackingRepository.findAll().stream()
                .map(e -> e.getTrackingId())
                .distinct()
                .count();
        long resolved = trackingRepository.countByStatusIgnoreCase("RESOLVED");
        long escalated = trackingRepository.countByStatusIgnoreCase("ESCALATED");

        long totalNotifs = notificationRepository.count();
        long sentNotifs = notificationRepository.countByStatus(NotificationStatus.SENT);
        long failedNotifs = notificationRepository.countByStatus(NotificationStatus.FAILED);

        return DashboardResponse.builder()
                .totalTrackedComplaints(distinctComplaints)
                .totalTimelineEvents(totalEvents)
                .resolvedCount(resolved)
                .escalatedCount(escalated)
                .totalNotifications(totalNotifs)
                .sentNotifications(sentNotifs)
                .failedNotifications(failedNotifs)
                .pendingCount(getPendingComplaints().size())
                .recentCount(Math.min(getRecentComplaints().size(), 10))
                .build();
    }

    @Override
    public List<TrackingResponse> getPendingComplaints() {
        return uniqueLatest().stream()
                .filter(h -> h.getStatus() != null
                        && !h.getStatus().equalsIgnoreCase("RESOLVED")
                        && !h.getStatus().equalsIgnoreCase("CLOSED"))
                .map(h -> toTracking(h))
                .toList();
    }

    @Override
    public List<TrackingResponse> getResolvedComplaints() {
        return trackingRepository.findByStatusIgnoreCaseOrderByEventTimestampDesc("RESOLVED").stream()
                .map(h -> toTracking(h))
                .distinct()
                .limit(100)
                .toList();
    }

    @Override
    public List<TrackingResponse> getEscalatedComplaints() {
        return trackingRepository.findByStatusIgnoreCaseOrderByEventTimestampDesc("ESCALATED").stream()
                .map(h -> toTracking(h))
                .distinct()
                .limit(100)
                .toList();
    }

    @Override
    public List<TrackingResponse> getRecentComplaints() {
        return trackingRepository.findAllByOrderByEventTimestampDesc().stream()
                .map(h -> toTracking(h))
                .distinct()
                .limit(20)
                .toList();
    }

    private List<TrackingHistory> uniqueLatest() {
        return trackingRepository.findAllByOrderByEventTimestampDesc().stream()
                .collect(Collectors.toMap(
                        TrackingHistory::getComplaintId,
                        h -> h,
                        (first, second) -> first))
                .values().stream().toList();
    }

    private TrackingResponse toTracking(TrackingHistory h) {
        List<TimelineResponse> timeline = trackingRepository
                .findByComplaintIdOrderByEventTimestampAsc(h.getComplaintId()).stream()
                .map(e -> TimelineResponse.builder()
                        .id(e.getId())
                        .complaintId(e.getComplaintId())
                        .trackingId(e.getTrackingId())
                        .status(e.getStatus())
                        .headline(e.getHeadline())
                        .details(e.getDetails())
                        .district(e.getDistrict())
                        .departmentName(e.getDepartmentName())
                        .updatedBy(e.getUpdatedBy())
                        .eventTimestamp(e.getEventTimestamp())
                        .build())
                .toList();
        return TrackingResponse.builder()
                .trackingId(h.getTrackingId())
                .complaintId(h.getComplaintId())
                .currentStatus(h.getStatus())
                .district(h.getDistrict())
                .departmentName(h.getDepartmentName())
                .lastUpdated(h.getEventTimestamp())
                .timeline(timeline)
                .build();
    }
}