package com.notification.entity;

import java.time.LocalDateTime;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "tracking_history", indexes = {
        @Index(name = "idx_tracking_complaint_id", columnList = "complaintId"),
        @Index(name = "idx_tracking_id", columnList = "trackingId")
})
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrackingHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long complaintId;

    @Column(nullable = false, length = 40)
    private String trackingId;

    @Column(nullable = false, length = 40)
    private String status;

    @Column(nullable = false, length = 200)
    private String headline;

    @Column(length = 1000)
    private String details;

    @Column(length = 80)
    private String district;

    @Column(length = 120)
    private String departmentName;

    @Column(length = 120)
    private String updatedBy;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime eventTimestamp;
}