package com.campus.eventmanager.catalog.attendee.infrastructure.entity;

import com.campus.eventmanager.catalog.attendee.domain.enums.AttendeeStatus;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Table(name = "attendee")
@Getter
@Setter
@NoArgsConstructor
@ToString
@Entity
public class AttendeeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "organizer_id")
    private UUID organizerId;

    @Enumerated(EnumType.STRING)
    private AttendeeStatus status;
}
