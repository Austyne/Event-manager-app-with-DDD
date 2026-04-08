package com.campus.eventmanager.catalog.organizer.infrastructure.persistance;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;
import com.campus.eventmanager.catalog.organizer.domain.model.Organizer;
import com.campus.eventmanager.catalog.organizer.domain.model.valueobj.OrganizerId;
import com.campus.eventmanager.catalog.organizer.application.repository.OrganizerRepository;
import com.campus.eventmanager.catalog.organizer.infrastructure.entity.OrganizerEntity;
import com.campus.eventmanager.catalog.organizer.infrastructure.mapper.OrganizerMapper;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.UserId;

@Repository
public class OrganizerRepositoryImpl implements OrganizerRepository {

    final private JpaOrganizerRepository jpaOrganizerRepository;
    final private OrganizerMapper organizerMapper;

    public OrganizerRepositoryImpl(JpaOrganizerRepository jpaOrganizerRepository, OrganizerMapper organizerMapper) {
        this.organizerMapper = organizerMapper;
        this.jpaOrganizerRepository = jpaOrganizerRepository;
    }

    @Override
    public List<Organizer> findAll() {
        return jpaOrganizerRepository
                .findAll()
                .stream()
                .map(organizerMapper::toDomain)
                .toList();
    }

    @Override
    public Optional<Organizer> findOrganizerById(
            OrganizerId id) {
        return jpaOrganizerRepository
                .findById(id.value())
                .map(organizerMapper::toDomain);
    }

    @Override
    public boolean existsOrganizerById(
            OrganizerId organizerId) {
        return jpaOrganizerRepository.existsById(organizerId.value());
    }

    @Override
    public Organizer save(Organizer organizer) {
        OrganizerEntity entity = organizerMapper.toEntity(organizer);

        return organizerMapper.toDomain(
                jpaOrganizerRepository.save(entity));
    }

    @Override
    public void delete(OrganizerId id) {
        jpaOrganizerRepository.deleteById(id.value());
    }

    @Override
    public Organizer findOrganizerByUserId(UserId userId) {
        OrganizerEntity entity =jpaOrganizerRepository.findOrganizerEntityByUserId(userId)
            .orElseThrow(() -> new RuntimeException("Organizer not found for UserId: " + userId.value()));
        return organizerMapper.toDomain(entity);
    }
}
