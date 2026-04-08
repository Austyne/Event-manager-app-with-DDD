package com.campus.eventmanager.catalog.notification.domain.model;

import com.campus.eventmanager.catalog.notification.domain.enums.NotificationStatus;
import com.campus.eventmanager.catalog.notification.domain.model.valueobj.NotificationId;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.UserId;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDateTime;

@Getter
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@NoArgsConstructor
public class Notification {

    @EqualsAndHashCode.Include
    private NotificationId id;

    private UserId recipientId;
    private String subject;
    private String body;
    private LocalDateTime sentAt;
    private NotificationStatus status;

    public Notification(UserId recipientId, String subject, String body) {
        this.id = new NotificationId();
        this.recipientId = recipientId;
        this.subject = subject;
        this.body = body;
        this.status = NotificationStatus.PENDING;
        this.sentAt = LocalDateTime.now();
    }

    public void markAsSent() {
        this.status = NotificationStatus.SENT;
    }

    public void markAsFailed() {
        this.status = NotificationStatus.FAILED;
    }
}
