package com.campus.eventmanager.catalog.booking.infrastructure.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;


import java.time.Instant;

@Entity
@Table(name = "booking")
@NoArgsConstructor
@Getter
@Setter
@ToString
public class BookingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID roomId;

    @Column(nullable = false)
    private UUID eventId;

    @Column(nullable = false)
    private Instant startTime;

    @Column(nullable = false)
    private Instant endTime;

    @Column
    private UUID updatedBy;

    @Column
    private Instant updatedAt;
}
