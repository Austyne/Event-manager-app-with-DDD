package com.campus.eventmanager.catalog.booking.infrastructure.mapper;

import org.mapstruct.Mapper;

import com.campus.eventmanager.catalog.booking.domain.model.Booking;
import com.campus.eventmanager.catalog.booking.infrastructure.entity.BookingEntity;
import com.campus.eventmanager.shared.infrastructure.mapper.ValueObjectMapper;

@Mapper(componentModel = "spring", uses = ValueObjectMapper.class)
public interface BookingMapper {

    Booking toDomain (BookingEntity entity);

    BookingEntity toEntity (Booking booking);
}
