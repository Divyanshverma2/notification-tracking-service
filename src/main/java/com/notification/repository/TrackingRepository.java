package com.notification.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.notification.entity.TrackingHistory;

public interface TrackingRepository extends JpaRepository<TrackingHistory, Long> {

    List<TrackingHistory> findByTrackingIdOrderByEventTimestampAsc(String trackingId);

    List<TrackingHistory> findByComplaintIdOrderByEventTimestampAsc(Long complaintId);

    long countByStatusIgnoreCase(String status);

    List<TrackingHistory> findByUpdatedByIgnoreCaseOrderByEventTimestampDesc(String updatedBy);

    List<TrackingHistory> findByStatusIgnoreCaseOrderByEventTimestampDesc(String status);

    List<TrackingHistory> findAllByOrderByEventTimestampDesc();
}