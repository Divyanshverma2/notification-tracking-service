package com.notification.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.notification.entity.Notification;
import com.notification.enums.NotificationStatus;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByRecipientIgnoreCaseOrderByCreatedAtDesc(String recipient);

    List<Notification> findByComplaintIdOrderByCreatedAtDesc(Long complaintId);

    long countByStatus(NotificationStatus status);

    List<Notification> findByRecipientIgnoreCaseAndStatusNotOrderByCreatedAtDesc(
            String recipient, NotificationStatus status);
}