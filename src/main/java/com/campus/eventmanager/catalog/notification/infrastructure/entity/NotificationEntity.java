package com.campus.eventmanager.catalog.notification.infrastructure.entity;

import com.campus.eventmanager.catalog.notification.domain.enums.NotificationStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Table(name = "notification")
@Getter
@Setter
@NoArgsConstructor
@ToString
@Entity
public class NotificationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "recipient_id", nullable = false)
    private UUID recipientId;

    private String subject;
    
    @Column(columnDefinition = "TEXT")
    private String body;

    private LocalDateTime sentAt;

    @Enumerated(EnumType.STRING)
    private NotificationStatus status;
}
