package com.campus.eventmanager.catalog.organizer.application.mapper;

import org.mapstruct.Mapper;

import com.campus.eventmanager.catalog.organizer.application.dto.CreateOrganizerResponse;
import com.campus.eventmanager.catalog.organizer.application.dto.OrganizerDetailsResponse;
import com.campus.eventmanager.catalog.organizer.application.dto.UpdateOrganizerResponse;
import com.campus.eventmanager.catalog.organizer.domain.model.Organizer;
import com.campus.eventmanager.shared.infrastructure.mapper.ValueObjectMapper;

@Mapper(componentModel = "spring", uses = ValueObjectMapper.class)
public interface OrganizerDTOMapper {

    CreateOrganizerResponse toCreateOrganizerResponse(Organizer domain);

    UpdateOrganizerResponse toUpdateOrganizerResponse(Organizer domain);

    OrganizerDetailsResponse toOrganizerDetailsResponse(Organizer domain);

}
