package com.campus.eventmanager.catalog.room.service;

import com.campus.eventmanager.catalog.room.application.dto.AdminRoomDetailsResponse;
import com.campus.eventmanager.catalog.room.application.dto.RoomDetailsResponse;
import com.campus.eventmanager.catalog.room.application.mapper.RoomDTOMapper;
import com.campus.eventmanager.catalog.room.application.repository.RoomRepository;
import com.campus.eventmanager.catalog.room.application.service.impl.RoomQueriesServiceImpl;
import com.campus.eventmanager.catalog.room.domain.exceptions.RoomNotFoundException;
import com.campus.eventmanager.catalog.room.domain.model.Room;
import com.campus.eventmanager.catalog.room.domain.model.valueobj.RoomId;
import com.campus.eventmanager.catalog.user.domain.enums.Role;
import com.campus.eventmanager.shared.application.adapters.CurrentUserProvider;
import com.campus.eventmanager.shared.domain.exceptions.UnauthorizedActionException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Collections;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RoomQueriesServiceImplTest {

    @Mock
    private RoomRepository roomRepository;
    @Mock
    private RoomDTOMapper roomDTOMapper;
    @Mock
    private CurrentUserProvider currentUserProvider;

    @InjectMocks
    private RoomQueriesServiceImpl roomQueriesService;

    // Common test constants
    private final RoomId roomId = new RoomId(UUID.randomUUID());
    private final Instant now = Instant.now();

    @Nested
    @DisplayName("getRoomById")
    class GetRoomByIdTests {

        @Test
        @DisplayName("Should return room details when room exists")
        void shouldReturnRoomDetailsSuccessfully() {
            // Arrange
            Room room = mock(Room.class);
            RoomDetailsResponse expectedResponse = mock(RoomDetailsResponse.class);

            given(roomRepository.getRoomById(roomId)).willReturn(Optional.of(room));
            given(roomDTOMapper.toDetailsResponse(room)).willReturn(expectedResponse);

            // Act
            RoomDetailsResponse result = roomQueriesService.getRoomById(roomId);

            // Assert
            assertThat(result).isEqualTo(expectedResponse);
            verify(roomRepository).getRoomById(roomId);
        }

        @Test
        @DisplayName("Should throw RoomNotFoundException when room does not exist")
        void shouldThrowExceptionWhenRoomNotFound() {
            // Arrange
            given(roomRepository.getRoomById(roomId)).willReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> roomQueriesService.getRoomById(roomId))
                    .isInstanceOf(RoomNotFoundException.class)
                    .hasMessage("Room not found");
        }
    }

    @Nested
    @DisplayName("getAvailableRooms")
    class GetAvailableRoomsTests {

        @Test
        @DisplayName("Should throw UnauthorizedActionException when user is a STUDENT")
        void shouldThrowExceptionForStudent() {
            // Arrange
            given(currentUserProvider.hasRole(Role.STUDENT)).willReturn(true);

            // Act & Assert
            assertThatThrownBy(() -> roomQueriesService.getAvailableRooms(now))
                    .isInstanceOf(UnauthorizedActionException.class)
                    .hasMessage("Access denied");

            verify(roomRepository, never()).getAvailableRooms(any());
        }

        @Test
        @DisplayName("Should return set of rooms when user is authorized and rooms exist")
        void shouldReturnRoomsForAuthorizedUser() {
            // Arrange
            Room room = mock(Room.class);
            RoomDetailsResponse responseDto = mock(RoomDetailsResponse.class);

            given(currentUserProvider.hasRole(Role.STUDENT)).willReturn(false);
            given(roomRepository.getAvailableRooms(now)).willReturn(Set.of(room));
            given(roomDTOMapper.toDetailsResponse(room)).willReturn(responseDto);

            // Act
            Set<RoomDetailsResponse> result = roomQueriesService.getAvailableRooms(now);

            // Assert
            assertThat(result).hasSize(1);
            assertThat(result).contains(responseDto);
        }

        @Test
        @DisplayName("Should return empty set when no rooms are available")
        void shouldReturnEmptySet() {
            // Arrange
            given(currentUserProvider.hasRole(Role.STUDENT)).willReturn(false);
            given(roomRepository.getAvailableRooms(now)).willReturn(Collections.emptySet());

            // Act
            Set<RoomDetailsResponse> result = roomQueriesService.getAvailableRooms(now);

            // Assert
            assertThat(result).isEmpty();
            verify(roomDTOMapper, never()).toDetailsResponse(any());
        }
    }

    @Nested
    @DisplayName("isRoomAvailable")
    class IsRoomAvailableTests {

        @Test
        @DisplayName("Should throw exception when user is STUDENT")
        void shouldThrowExceptionForStudent() {
            // Arrange
            given(currentUserProvider.hasRole(Role.STUDENT)).willReturn(true);

            // Act & Assert
            assertThatThrownBy(() -> roomQueriesService.isRoomAvailable(roomId, now))
                    .isInstanceOf(UnauthorizedActionException.class);

            verify(roomRepository, never()).isRoomAvailable(any(), any());
        }

        @Test
        @DisplayName("Should return true/false based on repository result")
        void shouldReturnAvailabilityStatus() {
            // Arrange
            given(currentUserProvider.hasRole(Role.STUDENT)).willReturn(false);
            given(roomRepository.isRoomAvailable(roomId, now)).willReturn(true);

            // Act
            boolean result = roomQueriesService.isRoomAvailable(roomId, now);

            // Assert
            assertThat(result).isTrue();
        }
    }

    @Nested
    @DisplayName("getAdminRoomById")
    class GetAdminRoomByIdTests {

        @Test
        @DisplayName("Should throw UnauthorizedActionException when user is NOT ADMIN")
        void shouldThrowExceptionForNonAdmin() {
            // Arrange
            // This assumes logic: if (!hasRole(ADMIN)) throw...
            given(currentUserProvider.hasRole(Role.ADMIN)).willReturn(false);

            // Act & Assert
            assertThatThrownBy(() -> roomQueriesService.getAdminRoomById(roomId))
                    .isInstanceOf(UnauthorizedActionException.class)
                    .hasMessage("Access denied");

            verify(roomRepository, never()).getRoomById(any());
        }

        @Test
        @DisplayName("Should return admin details when user is ADMIN and room exists")
        void shouldReturnAdminDetails() {
            // Arrange
            Room room = mock(Room.class);
            AdminRoomDetailsResponse adminResponse = mock(AdminRoomDetailsResponse.class);

            given(currentUserProvider.hasRole(Role.ADMIN)).willReturn(true);
            given(roomRepository.getRoomById(roomId)).willReturn(Optional.of(room));
            given(roomDTOMapper.toAdminDetailsResponse(room)).willReturn(adminResponse);

            // Act
            AdminRoomDetailsResponse result = roomQueriesService.getAdminRoomById(roomId);

            // Assert
            assertThat(result).isEqualTo(adminResponse);
        }

        @Test
        @DisplayName("Should throw RoomNotFoundException when ADMIN requests non-existent room")
        void shouldThrowNotFoundForAdmin() {
            // Arrange
            given(currentUserProvider.hasRole(Role.ADMIN)).willReturn(true);
            given(roomRepository.getRoomById(roomId)).willReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> roomQueriesService.getAdminRoomById(roomId))
                    .isInstanceOf(RoomNotFoundException.class);
        }
    }
}