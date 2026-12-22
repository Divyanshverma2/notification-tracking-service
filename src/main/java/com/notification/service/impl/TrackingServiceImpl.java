package com.notification.service.impl;

import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.notification.dto.TimelineResponse;
import com.notification.dto.TrackingResponse;
import com.notification.entity.TrackingHistory;
import com.notification.repository.TrackingRepository;
import com.notification.service.TrackingService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TrackingServiceImpl implements TrackingService {

    private final TrackingRepository trackingRepository;

    @Override
    @Transactional
    public TimelineResponse recordEvent(
            Long complaintId,
            String trackingId,
            String status,
            String headline,
            String details,
            String district,
            String departmentName,
            String updatedBy
    ) {
        TrackingHistory entry = TrackingHistory.builder()
                .complaintId(complaintId)
                .trackingId(trackingId)
                .status(status)
                .headline(headline)
                .details(details)
                .district(district)
                .departmentName(departmentName)
                .updatedBy(updatedBy != null && !updatedBy.isBlank() ? updatedBy : "SYSTEM")
                .build();

        return toTimelineResponse(trackingRepository.save(entry));
    }

    @Override
    @Transactional(readOnly = true)
    public TrackingResponse getTrackingByTrackingId(String trackingId) {
        List<TrackingHistory> events = trackingRepository.findByTrackingIdOrderByEventTimestampAsc(trackingId);
        if (events.isEmpty()) {
            throw new NoSuchElementException("No tracking history found for trackingId: " + trackingId);
        }
        TrackingHistory latest = events.get(events.size() - 1);
        return TrackingResponse.builder()
                .trackingId(trackingId)
                .complaintId(latest.getComplaintId())
                .currentStatus(latest.getStatus())
                .district(latest.getDistrict())
                .departmentName(latest.getDepartmentName())
                .lastUpdated(latest.getEventTimestamp())
                .timeline(events.stream().map(this::toTimelineResponse).toList())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TimelineResponse> getTimelineByComplaintId(Long complaintId) {
        return trackingRepository.findByComplaintIdOrderByEventTimestampAsc(complaintId).stream()
                .map(this::toTimelineResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public TrackingResponse getTrackingByComplaintId(Long complaintId) {
        List<TrackingHistory> events = trackingRepository.findByComplaintIdOrderByEventTimestampAsc(complaintId);
        if (events.isEmpty()) {
            throw new NoSuchElementException("No tracking history found for complaintId: " + complaintId);
        }
        TrackingHistory latest = events.get(events.size() - 1);
        return toTrackingResponse(latest, events);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TrackingResponse> getMyComplaints(String userKey) {
        return uniqueTrackingResponses(trackingRepository.findByUpdatedByIgnoreCaseOrderByEventTimestampDesc(userKey));
    }

    @Override
    @Transactional(readOnly = true)
    public List<TrackingResponse> getTrackingByStatus(String status) {
        return uniqueTrackingResponses(trackingRepository.findByStatusIgnoreCaseOrderByEventTimestampDesc(status));
    }

    @Override
    @Transactional(readOnly = true)
    public TrackingResponse getProgressByComplaintId(Long complaintId) {
        return getTrackingByComplaintId(complaintId);
    }

    private List<TrackingResponse> uniqueTrackingResponses(List<TrackingHistory> entries) {
        return entries.stream()
                .filter(h -> h.getComplaintId() != null)
                .collect(java.util.stream.Collectors.toMap(
                        TrackingHistory::getComplaintId,
                        h -> h,
                        (first, second) -> first))
                .values().stream()
                .map(h -> toTrackingResponse(h,
                        trackingRepository.findByComplaintIdOrderByEventTimestampAsc(h.getComplaintId())))
                .toList();
    }

    private TrackingResponse toTrackingResponse(TrackingHistory latest, List<TrackingHistory> events) {
        return TrackingResponse.builder()
                .trackingId(latest.getTrackingId())
                .complaintId(latest.getComplaintId())
                .currentStatus(latest.getStatus())
                .district(latest.getDistrict())
                .departmentName(latest.getDepartmentName())
                .lastUpdated(latest.getEventTimestamp())
                .timeline(events.stream().map(this::toTimelineResponse).toList())
                .build();
    }

    private TimelineResponse toTimelineResponse(TrackingHistory h) {
        return TimelineResponse.builder()
                .id(h.getId())
                .complaintId(h.getComplaintId())
                .trackingId(h.getTrackingId())
                .status(h.getStatus())
                .headline(h.getHeadline())
                .details(h.getDetails())
                .district(h.getDistrict())
                .departmentName(h.getDepartmentName())
                .updatedBy(h.getUpdatedBy())
                .eventTimestamp(h.getEventTimestamp())
                .build();
    }
}