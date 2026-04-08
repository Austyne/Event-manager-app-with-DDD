package com.campus.eventmanager.catalog.room.infrastructure.persistance;

import com.campus.eventmanager.catalog.room.domain.model.valueobj.RoomId;
import com.campus.eventmanager.catalog.room.infrastructure.entity.RoomEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

@Repository
public interface JpaRoomRepository extends JpaRepository<RoomEntity, UUID> {

    @Query("""
        SELECT room
        FROM RoomEntity room
        WHERE room.id NOT IN (
             SELECT booking.roomId
             FROM BookingEntity booking
             WHERE :date
             BETWEEN booking.startTime AND booking.endTime
           )
     """)
    Set<RoomEntity> getAvailableRooms(@Param("date") Instant time);

    @Query("""
        SELECT COUNT(booking) = 0
        FROM BookingEntity booking
        WHERE booking.roomId = :roomId
        AND :time BETWEEN booking.startTime AND booking.endTime
     """)
    boolean isRoomAvailable(
           @Param("roomId") RoomId id,
           @Param("time") Instant time
    );

    boolean existsByName(String name);
}
