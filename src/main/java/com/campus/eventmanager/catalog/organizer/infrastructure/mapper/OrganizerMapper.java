package com.campus.eventmanager.catalog.organizer.infrastructure.mapper;

import org.mapstruct.Mapper;

import com.campus.eventmanager.catalog.organizer.domain.model.Organizer;
import com.campus.eventmanager.catalog.organizer.infrastructure.entity.OrganizerEntity;
import com.campus.eventmanager.shared.infrastructure.mapper.ValueObjectMapper;

@Mapper(componentModel = "spring", uses = ValueObjectMapper.class)
public interface OrganizerMapper {

    Organizer toDomain(OrganizerEntity entity);

    OrganizerEntity toEntity(Organizer organizer);

}
