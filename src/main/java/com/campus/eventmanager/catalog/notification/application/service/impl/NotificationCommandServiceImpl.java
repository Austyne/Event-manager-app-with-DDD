package com.campus.eventmanager.catalog.notification.application.service.impl;

import com.campus.eventmanager.catalog.notification.application.command.NotificationCommandService;
import com.campus.eventmanager.catalog.notification.application.repository.NotificationRepository;
import com.campus.eventmanager.catalog.notification.application.service.EmailService;
import com.campus.eventmanager.catalog.notification.domain.model.Notification;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificationCommandServiceImpl implements NotificationCommandService {

    private final NotificationRepository notificationRepository;
    private final EmailService emailService;

    @Override
    @Transactional
    public void createAndSendNotification(UserId recipientId, String recipientEmail, String subject, String body) {
        // 1. Create and persist PENDING notification
        Notification notification = new Notification(recipientId, subject, body);
        notificationRepository.save(notification);

        try {
            // 2. Send Email
            emailService.sendEmail(recipientEmail, subject, body);

            // 3. Update status to SENT
            notification.markAsSent();
        } catch (Exception e) {
            // 4. Handle failure
            notification.markAsFailed();
        }
        
        // 5. Save final state
        notificationRepository.save(notification);
    }
}
