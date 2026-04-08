package com.campus.eventmanager.catalog.room.infrastructure.persistance;
import com.campus.eventmanager.catalog.room.application.repository.RoomRepository;
import com.campus.eventmanager.catalog.room.domain.model.Room;
import com.campus.eventmanager.catalog.room.domain.model.valueobj.RoomId;
import com.campus.eventmanager.catalog.room.domain.model.valueobj.RoomName;
import com.campus.eventmanager.catalog.room.infrastructure.entity.RoomEntity;
import com.campus.eventmanager.catalog.room.infrastructure.mapper.RoomMapper;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Repository
public class RoomRepositoryImpl implements RoomRepository {

    final private RoomMapper roomMapper;
    final private JpaRoomRepository jpaRoomRepository;

    public RoomRepositoryImpl(
            RoomMapper roomMapper,
            JpaRoomRepository jpaRoomRepository
    ) {
        this.roomMapper = roomMapper;
        this.jpaRoomRepository = jpaRoomRepository;
    }

    @Override
    public Optional<Room> getRoomById(RoomId id) {
        return jpaRoomRepository
                .findById(id.value())
                .map(roomMapper::toDomain);
    }

    @Override
    public boolean existsRoomByName(RoomName name) {
        return jpaRoomRepository
                .existsByName(name.value());
    }

    @Override
    public boolean isRoomAvailable(RoomId id, Instant time) {
        return jpaRoomRepository
                .isRoomAvailable(id, time);
    }

    @Override
    public Set<Room> getAvailableRooms(Instant time) {
        return jpaRoomRepository
                .getAvailableRooms(time)
                .stream()
                .map(roomMapper::toDomain)
                .collect(Collectors.toSet());
    }

    @Override
    public Room save(Room room) {
        RoomEntity entity = roomMapper
                .toEntity(room);

        return roomMapper.toDomain(
                jpaRoomRepository.save(entity)
        );
    }

    @Override
    public void delete (RoomId id) {
        jpaRoomRepository.deleteById(id.value());
    }
}
