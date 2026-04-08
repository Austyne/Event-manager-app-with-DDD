package com.campus.eventmanager.catalog.event.infrastructure.entity;

import com.campus.eventmanager.catalog.event.domain.enums.EventStatus;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

import java.util.UUID;

@Table(name = "event")
@Getter
@Setter
@NoArgsConstructor
@ToString
@Entity
public class EventEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "booking_id")
    private UUID bookingId;

    @Column(name = "organizer_id")
    private UUID organizerId;

    @Column(name = "room_id", nullable = false)
    private UUID roomId;

    // @Enumerated(EnumType.STRING)
    // private Set<Role> allowedRoles;

    @Column(nullable = false)
    private LocalDateTime startDateTime;

    @Column(nullable = false)
    private LocalDateTime endDateTime;

    @Column(nullable = false)
    private EventStatus status;

    @Column(nullable = false)
    private int capacity;

    @Column(nullable = false)
    private String name;

}
