package com.campus.eventmanager.catalog.booking.infrastructure.persistence;


import com.campus.eventmanager.catalog.booking.application.repository.BookingRepository;
import com.campus.eventmanager.catalog.booking.domain.model.Booking;
import com.campus.eventmanager.catalog.booking.domain.model.valueobj.BookingId;
import com.campus.eventmanager.catalog.booking.infrastructure.entity.BookingEntity;
import com.campus.eventmanager.catalog.booking.infrastructure.mapper.BookingMapper;
import com.campus.eventmanager.catalog.room.domain.model.valueobj.RoomId;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

@Repository
public class BookingRepositoryImpl implements BookingRepository {

    final private JpaBookingRepository jpaBookingRepository;
    final private BookingMapper bookingMapper;

    public BookingRepositoryImpl(JpaBookingRepository jpaBookingRepository, BookingMapper bookingMapper){
        this.bookingMapper = bookingMapper;
        this.jpaBookingRepository = jpaBookingRepository;
    }

    @Override
    public List<Booking> findAll() {
        return jpaBookingRepository
                .findAll()
                .stream()
                .map(bookingMapper::toDomain)
                .toList();
    }

    @Override
    public Optional<Booking> findBookingById(BookingId id){
        return jpaBookingRepository
                .findById(id.value())
                .map(bookingMapper::toDomain);
    }

    @Override
    public boolean existsBookingById(BookingId bookingId) {
        return jpaBookingRepository.existsById(bookingId.value());
    }

    @Override
    public Booking save(Booking booking){
        BookingEntity entity = bookingMapper.toEntity(booking);

        return bookingMapper.toDomain(
                jpaBookingRepository.save(entity));
    }

    @Override
    public void delete(BookingId id){
        jpaBookingRepository.deleteById(id.value());
    }

}
