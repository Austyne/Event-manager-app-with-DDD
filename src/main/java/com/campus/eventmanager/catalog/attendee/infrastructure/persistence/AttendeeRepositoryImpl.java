package com.campus.eventmanager.catalog.attendee.infrastructure.persistence;

import com.campus.eventmanager.catalog.attendee.application.repository.AttendeeRepository;
import com.campus.eventmanager.catalog.attendee.domain.model.Attendee;
import com.campus.eventmanager.catalog.attendee.domain.model.valueobj.AttendeeId;
import com.campus.eventmanager.catalog.attendee.infrastructure.entity.AttendeeEntity;
import com.campus.eventmanager.catalog.attendee.infrastructure.mapper.AttendeeMapper;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.UserId;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class AttendeeRepositoryImpl implements AttendeeRepository {

    private final JpaAttendeeRepository jpaAttendeeRepository;
    private final AttendeeMapper attendeeMapper;

    @Override
    public Attendee save(Attendee attendee) {
        AttendeeEntity entity = attendeeMapper.toEntity(attendee);
        AttendeeEntity savedEntity = jpaAttendeeRepository.save(entity);
        return attendeeMapper.toDomain(savedEntity);
    }

    @Override
    public Optional<Attendee> findById(AttendeeId id) {
        return jpaAttendeeRepository.findById(id.value())
                .map(attendeeMapper::toDomain);
    }

    @Override
    public Attendee findAttendeeByUserId(UserId id) {
        AttendeeEntity entity = jpaAttendeeRepository.findAttendeeByUserId(id.value())
                .orElseThrow(() -> new RuntimeException("Attendee not found for UserId: " + id.value()));
        return attendeeMapper.toDomain(entity);
    }
}
