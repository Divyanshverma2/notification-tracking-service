package com.notification.dto;

import java.time.LocalDateTime;

import com.notification.enums.NotificationStatus;
import com.notification.enums.NotificationType;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class NotificationResponse {

    private Long id;
    private Long complaintId;
    private String trackingId;
    private NotificationType type;
    private String recipient;
    private String subject;
    private String message;
    private NotificationStatus status;
    private String failureReason;
    private LocalDateTime createdAt;
    private LocalDateTime sentAt;
}