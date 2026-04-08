package com.campus.eventmanager.catalog.event.infrastructure.persistance;

import com.campus.eventmanager.catalog.event.application.repository.EventRepository;
import com.campus.eventmanager.catalog.event.domain.model.Event;
import com.campus.eventmanager.catalog.event.domain.model.valueobj.EventId;

import com.campus.eventmanager.catalog.event.infrastructure.entity.EventEntity;
import com.campus.eventmanager.catalog.event.infrastructure.mapper.EventMapper;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

@Repository
public class EventRepositoryImpl implements EventRepository {
    final private JpaEventRepository jpaEventRepository;
    final private EventMapper eventMapper;
    public EventRepositoryImpl(
            JpaEventRepository jpaEventRepository,
            EventMapper eventMapper
    ) {
        this.jpaEventRepository = jpaEventRepository;
        this.eventMapper = eventMapper;
    }

    @Override
    public Optional<Event> getEventById(EventId id) {
        return jpaEventRepository
                .findById(id.value())
                .map(eventMapper::toDomain);
    }

    @Override
    public boolean existsEventByName(String name) {
        return jpaEventRepository
                .existsByName(name);
    }

    @Override
    public Event save(Event event) {
        EventEntity entity = eventMapper
                .toEntity(event);

        return eventMapper.toDomain(
                jpaEventRepository.save(entity)
        );
    }

    @Override
    public void delete (EventId id) {
        jpaEventRepository.deleteById(id.value());
    }

    @Override
    public List<Event> getAllEvents() {
        return jpaEventRepository.findAll()
                .stream()
                .map(eventMapper::toDomain)
                .toList();
    }


    
}