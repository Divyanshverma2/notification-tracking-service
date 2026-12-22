package com.notification.listener;

import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import com.notification.dto.NotificationRequest;
import com.notification.enums.NotificationType;
import com.notification.event.ComplaintStatusChangedEvent;
import com.notification.service.NotificationService;
import com.notification.service.TrackingService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class ComplaintEventListener {

    private final TrackingService trackingService;
    private final NotificationService notificationService;

    @Async
    @EventListener
    public void onComplaintStatusChanged(ComplaintStatusChangedEvent event) {
        log.info("Received complaint event for trackingId={} status={}", event.trackingId(), event.status());
        trackingService.recordEvent(
                event.complaintId(),
                event.trackingId(),
                event.status(),
                event.headline(),
                event.details(),
                event.district(),
                event.departmentName(),
                event.updatedBy()
        );

        String body = "Complaint " + event.trackingId() + " status is now " + event.status() + ". " +
                (event.details() != null ? event.details() : "");

        if (event.recipientEmail() != null && !event.recipientEmail().isBlank()) {
            NotificationRequest emailReq = new NotificationRequest();
            emailReq.setComplaintId(event.complaintId());
            emailReq.setTrackingId(event.trackingId());
            emailReq.setType(NotificationType.EMAIL);
            emailReq.setRecipient(event.recipientEmail());
            emailReq.setSubject("UP Grievance Update - " + event.trackingId());
            emailReq.setMessage(body);
            notificationService.sendNotification(emailReq);
        }

        if (event.recipientPhone() != null && !event.recipientPhone().isBlank()) {
            NotificationRequest smsReq = new NotificationRequest();
            smsReq.setComplaintId(event.complaintId());
            smsReq.setTrackingId(event.trackingId());
            smsReq.setType(NotificationType.SMS);
            smsReq.setRecipient(event.recipientPhone());
            smsReq.setMessage(body);
            notificationService.sendNotification(smsReq);
        }
    }
}