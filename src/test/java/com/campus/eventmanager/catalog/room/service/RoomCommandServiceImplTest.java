package com.campus.eventmanager.catalog.room.service;

import com.campus.eventmanager.catalog.room.application.commands.CreateRoomCommand;
import com.campus.eventmanager.catalog.room.application.commands.DeleteRoomCommand;
import com.campus.eventmanager.catalog.room.application.commands.UpdateRoomCommand;
import com.campus.eventmanager.catalog.room.application.dto.CreateRoomResponse;
import com.campus.eventmanager.catalog.room.application.dto.UpdateRoomResponse;
import com.campus.eventmanager.catalog.room.application.mapper.RoomDTOMapper;
import com.campus.eventmanager.catalog.room.application.repository.RoomRepository;
import com.campus.eventmanager.catalog.room.application.service.impl.RoomCommandServiceImpl;
import com.campus.eventmanager.catalog.room.domain.exceptions.InvalidRoomNameException;
import com.campus.eventmanager.catalog.room.domain.exceptions.RoomNotFoundException;
import com.campus.eventmanager.catalog.room.domain.model.Room;
import com.campus.eventmanager.catalog.room.domain.model.valueobj.RoomId;
import com.campus.eventmanager.catalog.room.domain.model.valueobj.RoomName;
import com.campus.eventmanager.catalog.user.domain.enums.Role;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.UserId;
import com.campus.eventmanager.shared.application.adapters.CurrentUserProvider;
import com.campus.eventmanager.shared.domain.exceptions.UnauthorizedActionException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RoomCommandServiceImplTest {

    @Mock
    private RoomRepository roomRepository;
    @Mock
    private RoomDTOMapper roomDTOMapper;
    @Mock
    private CurrentUserProvider currentUserProvider;

    @InjectMocks
    private RoomCommandServiceImpl roomCommandService;

    // Helper variables
    private final UserId adminId = new UserId(UUID.randomUUID());
    private final RoomId roomId = new RoomId(UUID.randomUUID());
    private final String validName = "Conference Hall A";

    @Nested
    @DisplayName("createRoom")
    class CreateRoomTests {

        @Test
        @DisplayName("Should create room successfully when user is authorized and name is unique")
        void shouldCreateRoomSuccessfully() {
            // Arrange
            CreateRoomCommand command = new CreateRoomCommand(validName, 50);
            Room savedRoom = mock(Room.class);
            CreateRoomResponse expectedResponse = new CreateRoomResponse(roomId.value(), validName, 50);

            given(currentUserProvider.hasRole(Role.STUDENT)).willReturn(false);
            given(currentUserProvider.getCurrentUserId()).willReturn(adminId);
            given(roomRepository.existsRoomByName(any(RoomName.class))).willReturn(false);
            given(roomRepository.save(any(Room.class))).willReturn(savedRoom);
            given(roomDTOMapper.toCreateResponse(savedRoom)).willReturn(expectedResponse);

            // Act
            CreateRoomResponse response = roomCommandService.createRoom(command);

            // Assert
            assertThat(response).isEqualTo(expectedResponse);
            verify(roomRepository).save(any(Room.class));
        }

        @Test
        @DisplayName("Should throw UnauthorizedActionException when user is a STUDENT")
        void shouldThrowExceptionWhenUserIsStudent() {
            // Arrange
            CreateRoomCommand command = new CreateRoomCommand(validName, 50);
            given(currentUserProvider.hasRole(Role.STUDENT)).willReturn(true);

            // Act & Assert
            assertThatThrownBy(() -> roomCommandService.createRoom(command))
                    .isInstanceOf(UnauthorizedActionException.class)
                    .hasMessage("Students cannot create rooms");

            verify(roomRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw InvalidRoomNameException when room name already exists")
        void shouldThrowExceptionWhenNameDuplicate() {
            // Arrange
            CreateRoomCommand command = new CreateRoomCommand(validName, 50);
            given(currentUserProvider.hasRole(Role.STUDENT)).willReturn(false);
            given(currentUserProvider.getCurrentUserId()).willReturn(adminId);
            given(roomRepository.existsRoomByName(any(RoomName.class))).willReturn(true);

            // Act & Assert
            assertThatThrownBy(() -> roomCommandService.createRoom(command))
                    .isInstanceOf(InvalidRoomNameException.class)
                    .hasMessage("Room value already in use");

            verify(roomRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("updateRoom")
    class UpdateRoomTests {

        @Test
        @DisplayName("Should update room and save when changes are valid")
        void shouldUpdateAndSaveRoom() {
            // Arrange
            UpdateRoomCommand command = new UpdateRoomCommand(roomId.value(), "New Name", 100);
            Room existingRoom = spy(new Room(new RoomName("Old Name"), 50, adminId));
            Room updatedRoom = mock(Room.class);
            UpdateRoomResponse expectedResponse = new UpdateRoomResponse(roomId.value(), "New Name", 100);

            given(currentUserProvider.hasRole(Role.STUDENT)).willReturn(false);
            given(currentUserProvider.getCurrentUserId()).willReturn(adminId);
            given(roomRepository.getRoomById(any(RoomId.class))).willReturn(Optional.of(existingRoom));
            // Mocking logic: update returns true because values changed
            given(roomRepository.existsRoomByName(any(RoomName.class))).willReturn(false); // Name is unique
            given(roomRepository.save(existingRoom)).willReturn(updatedRoom);
            given(roomDTOMapper.toUpdateResponse(updatedRoom)).willReturn(expectedResponse);

            // Act
            UpdateRoomResponse response = roomCommandService.updateRoom(command);

            // Assert
            assertThat(response).isEqualTo(expectedResponse);
            verify(roomRepository).save(existingRoom);
        }

        @Test
        @DisplayName("Should return response without saving when no changes occur")
        void shouldNotSaveWhenNoChanges() {
            // Arrange
            String sameName = "Same Name";
            int sameCapacity = 50;

            UpdateRoomCommand command = new UpdateRoomCommand(roomId.value(), sameName, sameCapacity);
            Room existingRoom = new Room(new RoomName(sameName), sameCapacity, adminId);
            UpdateRoomResponse expectedResponse = new UpdateRoomResponse(roomId.value(), sameName, sameCapacity);

            given(currentUserProvider.hasRole(Role.STUDENT)).willReturn(false);
            given(currentUserProvider.getCurrentUserId()).willReturn(adminId);
            given(roomRepository.getRoomById(any(RoomId.class))).willReturn(Optional.of(existingRoom));
            given(roomDTOMapper.toUpdateResponse(existingRoom)).willReturn(expectedResponse);

            // Act
            UpdateRoomResponse response = roomCommandService.updateRoom(command);

            // Assert
            assertThat(response).isEqualTo(expectedResponse);
            verify(roomRepository, never()).save(any()); // Critical check
            verify(roomRepository, never()).existsRoomByName(any());
        }

        @Test
        @DisplayName("Should throw RoomNotFoundException when ID does not exist")
        void shouldThrowExceptionWhenRoomNotFound() {
            // Arrange
            UpdateRoomCommand command = new UpdateRoomCommand(roomId.value(), "Name", 10);
            given(currentUserProvider.hasRole(Role.STUDENT)).willReturn(false);
            given(currentUserProvider.getCurrentUserId()).willReturn(adminId);
            given(roomRepository.getRoomById(any(RoomId.class))).willReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> roomCommandService.updateRoom(command))
                    .isInstanceOf(RoomNotFoundException.class)
                    .hasMessage("Room not found");
        }

        @Test
        @DisplayName("Should throw InvalidRoomNameException when new name is taken")
        void shouldThrowExceptionWhenNewNameTaken() {
            // Arrange
            UpdateRoomCommand command = new UpdateRoomCommand(roomId.value(), "Taken Name", 100);
            Room existingRoom = new Room(new RoomName("Old Name"), 50, adminId);

            given(currentUserProvider.hasRole(Role.STUDENT)).willReturn(false);
            given(currentUserProvider.getCurrentUserId()).willReturn(adminId);
            given(roomRepository.getRoomById(any(RoomId.class))).willReturn(Optional.of(existingRoom));
            given(roomRepository.existsRoomByName(any(RoomName.class))).willReturn(true);

            // Act & Assert
            assertThatThrownBy(() -> roomCommandService.updateRoom(command))
                    .isInstanceOf(InvalidRoomNameException.class);

            verify(roomRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("deleteRoom")
    class DeleteRoomTests {

        @Test
        @DisplayName("Should delete room when it exists and user is authorized")
        void shouldDeleteRoomSuccessfully() {
            // Arrange
            DeleteRoomCommand command = new DeleteRoomCommand(roomId.value());
            Room existingRoom = mock(Room.class);
            given(existingRoom.getId()).willReturn(roomId);

            given(currentUserProvider.hasRole(Role.STUDENT)).willReturn(false);
            given(roomRepository.getRoomById(any(RoomId.class))).willReturn(Optional.of(existingRoom));

            // Act
            roomCommandService.deleteRoom(command);

            // Assert
            verify(roomRepository).delete(roomId);
        }

        @Test
        @DisplayName("Should throw RoomNotFoundException when attempting to delete non-existent room")
        void shouldThrowExceptionWhenRoomMissing() {
            // Arrange
            DeleteRoomCommand command = new DeleteRoomCommand(roomId.value());
            given(currentUserProvider.hasRole(Role.STUDENT)).willReturn(false);
            given(roomRepository.getRoomById(any(RoomId.class))).willReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> roomCommandService.deleteRoom(command))
                    .isInstanceOf(RoomNotFoundException.class);

            verify(roomRepository, never()).delete(any());
        }
    }
}