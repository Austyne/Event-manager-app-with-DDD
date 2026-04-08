package com.campus.eventmanager.catalog.event.infrastructure.persistance;

import com.campus.eventmanager.catalog.event.infrastructure.entity.EventEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface JpaEventRepository extends JpaRepository<EventEntity, UUID> {
    boolean existsByName(String name);
    EventEntity findByName(String name);
}
