package com.notification.service;

import java.util.List;

import com.notification.dto.NotificationRequest;
import com.notification.dto.NotificationResponse;
import com.notification.entity.NotificationPreference;

public interface NotificationService {

    NotificationResponse sendNotification(NotificationRequest request);

    List<NotificationResponse> getNotificationsByRecipient(String recipient);

    List<NotificationResponse> getNotificationsByComplaintId(Long complaintId);

    NotificationResponse markAsRead(Long notificationId);

    NotificationPreference upsertPreference(NotificationPreference preference);

    NotificationPreference getPreference(String userKey);

    List<NotificationResponse> getUnreadNotifications(String recipient);

    List<NotificationResponse> markAllAsRead(String recipient);

    void deleteNotification(Long notificationId);

    NotificationResponse sendEmailNotification(NotificationRequest request);

    NotificationResponse sendSmsNotification(NotificationRequest request);
}