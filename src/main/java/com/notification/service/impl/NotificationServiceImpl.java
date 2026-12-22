package com.notification.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.notification.dto.NotificationRequest;
import com.notification.dto.NotificationResponse;
import com.notification.entity.Notification;
import com.notification.entity.NotificationPreference;
import com.notification.enums.NotificationStatus;
import com.notification.repository.NotificationPreferenceRepository;
import com.notification.repository.NotificationRepository;
import com.notification.service.EmailService;
import com.notification.service.NotificationService;
import com.notification.service.SmsService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationServiceImpl implements NotificationService, EmailService, SmsService {

    private final NotificationRepository notificationRepository;
    private final NotificationPreferenceRepository preferenceRepository;
    private final JavaMailSender mailSender;

    @Value("${app.notification.default-sender-email:noreply@upgrievance.gov.in}")
    private String defaultSenderEmail;

    @Value("${app.notification.sms-provider-enabled:false}")
    private boolean smsProviderEnabled;

    @Override
    public void sendEmail(String to, String subject, String body) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(defaultSenderEmail);
        message.setTo(to);
        message.setSubject(subject != null ? subject : "UP Grievance Notification");
        message.setText(body);
        mailSender.send(message);
    }

    @Override
    public void sendSms(String phoneNumber, String message) {
        if (!smsProviderEnabled) {
            log.info("[SMS-SIMULATED] To={} | Message={}", phoneNumber, message);
            return;
        }
        log.info("[SMS-DISPATCHED] To={} | Message={}", phoneNumber, message);
    }

    @Override
    @Transactional
    public NotificationResponse sendNotification(NotificationRequest request) {
        Notification notification = Notification.builder()
                .complaintId(request.getComplaintId())
                .trackingId(request.getTrackingId())
                .type(request.getType())
                .recipient(request.getRecipient())
                .subject(request.getSubject())
                .message(request.getMessage())
                .status(NotificationStatus.PENDING)
                .build();

        notification = notificationRepository.save(notification);

        try {
            switch (request.getType()) {
                case EMAIL:
                    sendEmail(request.getRecipient(), request.getSubject(), request.getMessage());
                    break;
                case SMS:
                    sendSms(request.getRecipient(), request.getMessage());
                    break;
                case PUSH:
                case IN_APP:
                    log.info("[{} Notification] To={} | {}", request.getType(), request.getRecipient(), request.getMessage());
                    break;
            }
            notification.setStatus(NotificationStatus.SENT);
            notification.setSentAt(LocalDateTime.now());
        } catch (Exception ex) {
            notification.setStatus(NotificationStatus.FAILED);
            notification.setFailureReason(ex.getMessage());
            log.warn("Notification id={} failed: {}", notification.getId(), ex.getMessage());
        }

        return toResponse(notificationRepository.save(notification));
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationResponse> getNotificationsByRecipient(String recipient) {
        return notificationRepository.findByRecipientIgnoreCaseOrderByCreatedAtDesc(recipient).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationResponse> getNotificationsByComplaintId(Long complaintId) {
        return notificationRepository.findByComplaintIdOrderByCreatedAtDesc(complaintId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public NotificationResponse markAsRead(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new NoSuchElementException("Notification not found: " + notificationId));
        notification.setStatus(NotificationStatus.READ);
        return toResponse(notificationRepository.save(notification));
    }

    @Override
    @Transactional
    public NotificationPreference upsertPreference(NotificationPreference preference) {
        NotificationPreference existing = preferenceRepository.findByUserKeyIgnoreCase(preference.getUserKey())
                .orElseGet(NotificationPreference::new);

        existing.setUserKey(preference.getUserKey());
        existing.setEmail(preference.getEmail());
        existing.setPhone(preference.getPhone());
        if (preference.getEmailEnabled() != null) existing.setEmailEnabled(preference.getEmailEnabled());
        if (preference.getSmsEnabled() != null) existing.setSmsEnabled(preference.getSmsEnabled());
        if (preference.getPushEnabled() != null) existing.setPushEnabled(preference.getPushEnabled());
        if (preference.getInAppEnabled() != null) existing.setInAppEnabled(preference.getInAppEnabled());
        if (preference.getPreferredLanguage() != null) existing.setPreferredLanguage(preference.getPreferredLanguage());

        return preferenceRepository.save(existing);
    }

    @Override
    @Transactional(readOnly = true)
    public NotificationPreference getPreference(String userKey) {
        return preferenceRepository.findByUserKeyIgnoreCase(userKey)
                .orElseGet(() -> preferenceRepository.save(NotificationPreference.builder()
                        .userKey(userKey)
                        .email(userKey.contains("@") ? userKey : null)
                        .build()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationResponse> getUnreadNotifications(String recipient) {
        return notificationRepository.findByRecipientIgnoreCaseAndStatusNotOrderByCreatedAtDesc(
                        recipient, NotificationStatus.READ).stream()
                .map(this::toResponse).toList();
    }

    @Override
    @Transactional
    public List<NotificationResponse> markAllAsRead(String recipient) {
        List<Notification> unread = notificationRepository
                .findByRecipientIgnoreCaseAndStatusNotOrderByCreatedAtDesc(recipient, NotificationStatus.READ);
        for (Notification notification : unread) {
            notification.setStatus(NotificationStatus.READ);
            notificationRepository.save(notification);
        }
        return unread.stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional
    public void deleteNotification(Long notificationId) {
        if (!notificationRepository.existsById(notificationId)) {
            throw new NoSuchElementException("Notification not found: " + notificationId);
        }
        notificationRepository.deleteById(notificationId);
    }

    @Override
    @Transactional
    public NotificationResponse sendEmailNotification(NotificationRequest request) {
        request.setType(com.notification.enums.NotificationType.EMAIL);
        return sendNotification(request);
    }

    @Override
    @Transactional
    public NotificationResponse sendSmsNotification(NotificationRequest request) {
        request.setType(com.notification.enums.NotificationType.SMS);
        return sendNotification(request);
    }

    private NotificationResponse toResponse(Notification n) {
        return NotificationResponse.builder()
                .id(n.getId())
                .complaintId(n.getComplaintId())
                .trackingId(n.getTrackingId())
                .type(n.getType())
                .recipient(n.getRecipient())
                .subject(n.getSubject())
                .message(n.getMessage())
                .status(n.getStatus())
                .failureReason(n.getFailureReason())
                .createdAt(n.getCreatedAt())
                .sentAt(n.getSentAt())
                .build();
    }
}