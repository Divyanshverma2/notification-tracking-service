package com.notification.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PutMapping;

import com.notification.dto.NotificationRequest;
import com.notification.dto.NotificationResponse;
import com.notification.service.NotificationService;
import com.notification.util.ApiResponse;
import com.notification.entity.NotificationPreference;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @PostMapping("/send")
    public ResponseEntity<ApiResponse<NotificationResponse>> send(@Valid @RequestBody NotificationRequest request) {
        NotificationResponse response = notificationService.sendNotification(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Notification processed", response));
    }

    @GetMapping("/recipient")
    public ResponseEntity<ApiResponse<List<NotificationResponse>>> getByRecipient(@RequestParam("recipient") String recipient) {
        return ResponseEntity.ok(ApiResponse.ok("Notifications for recipient", notificationService.getNotificationsByRecipient(recipient)));
    }

    @GetMapping("/complaint/{complaintId}")
    public ResponseEntity<ApiResponse<List<NotificationResponse>>> getByComplaint(@PathVariable("complaintId") Long complaintId) {
        return ResponseEntity.ok(ApiResponse.ok("Notifications for complaint", notificationService.getNotificationsByComplaintId(complaintId)));
    }

    @PatchMapping("/{id}/read")
    public ResponseEntity<ApiResponse<NotificationResponse>> markRead(@PathVariable("id") Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Notification marked as read", notificationService.markAsRead(id)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<NotificationResponse>>> getMyNotifications(Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.ok("Notifications",
                notificationService.getNotificationsByRecipient(authentication.getName())));
    }

    @GetMapping("/unread")
    public ResponseEntity<ApiResponse<List<NotificationResponse>>> getUnread(Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.ok("Unread notifications",
                notificationService.getUnreadNotifications(authentication.getName())));
    }

    @PatchMapping("/read-all")
    public ResponseEntity<ApiResponse<List<NotificationResponse>>> markAllRead(Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.ok("Notifications marked as read",
                notificationService.markAllAsRead(authentication.getName())));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        notificationService.deleteNotification(id);
        return ResponseEntity.ok(ApiResponse.ok("Notification deleted", null));
    }

    @PostMapping("/email")
    public ResponseEntity<ApiResponse<NotificationResponse>> sendEmail(@Valid @RequestBody NotificationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.ok("Email notification processed",
                        notificationService.sendEmailNotification(request)));
    }

    @PostMapping("/sms")
    public ResponseEntity<ApiResponse<NotificationResponse>> sendSms(@Valid @RequestBody NotificationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.ok("SMS notification processed",
                        notificationService.sendSmsNotification(request)));
    }

    @GetMapping("/preferences")
    public ResponseEntity<ApiResponse<NotificationPreference>> getPreferences(Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.ok("Notification preferences",
                notificationService.getPreference(authentication.getName())));
    }

    @PutMapping("/preferences")
    public ResponseEntity<ApiResponse<NotificationPreference>> updatePreferences(
            Authentication authentication,
            @RequestBody NotificationPreference preference) {
        preference.setUserKey(authentication.getName());
        return ResponseEntity.ok(ApiResponse.ok("Notification preferences updated",
                notificationService.upsertPreference(preference)));
    }
}