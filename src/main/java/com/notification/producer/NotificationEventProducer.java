package com.notification.producer;

import java.time.LocalDateTime;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import com.notification.event.ComplaintStatusChangedEvent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationEventProducer {

    private final ApplicationEventPublisher eventPublisher;

    public void publishStatusChange(
            Long complaintId,
            String trackingId,
            String status,
            String headline,
            String details,
            String district,
            String departmentName,
            String updatedBy,
            String recipientEmail,
            String recipientPhone
    ) {
        ComplaintStatusChangedEvent event = new ComplaintStatusChangedEvent(
                complaintId,
                trackingId,
                status,
                headline,
                details,
                district,
                departmentName,
                updatedBy,
                recipientEmail,
                recipientPhone,
                LocalDateTime.now()
        );
        log.debug("Publishing complaint status event for trackingId={}", trackingId);
        eventPublisher.publishEvent(event);
    }
}