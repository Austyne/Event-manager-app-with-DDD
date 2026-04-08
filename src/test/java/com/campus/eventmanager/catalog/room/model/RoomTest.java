package com.campus.eventmanager.catalog.room.model;

import com.campus.eventmanager.catalog.room.domain.model.Room;
import com.campus.eventmanager.catalog.room.domain.model.valueobj.RoomId;
import com.campus.eventmanager.catalog.room.domain.model.valueobj.RoomName;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.UserId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class RoomTest {

    @Mock
    private RoomName roomName;
    @Mock
    private UserId userId;
    @Mock
    private RoomId roomId;

    @Nested
    @DisplayName("Constructor & Initialization")
    class InitializationTests {

        @Test
        @DisplayName("Should create a valid room with initial properties")
        void shouldCreateValidRoom() {
            // Arrange
            int capacity = 50;

            // Act
            Room room = new Room(roomName, capacity, userId);

            // Assert
            assertThat(room.getName()).as("Room name should match constructor argument").isEqualTo(roomName);
            assertThat(room.getCapacity()).as("Capacity should match constructor argument").isEqualTo(capacity);
            assertThat(room.getUpdatedBy()).as("UpdatedBy should match creator user").isEqualTo(userId);
            assertThat(room.getUpdatedAt()).as("UpdatedAt timestamp should be set").isNotNull();
        }
    }

    @Nested
    @DisplayName("Capacity Validation Rules")
    class CapacityValidationTests {

        @Test
        @DisplayName("Should throw exception when setting capacity to zero")
        void shouldThrowExceptionForZeroCapacity() {
            // Arrange
            Room room = new Room(roomName, 10, userId);

            // Act & Assert
            assertThatThrownBy(() -> room.setCapacity(0))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Room capacity must be greater than 0");
        }

        @Test
        @DisplayName("Should throw exception when setting capacity to negative value")
        void shouldThrowExceptionForNegativeCapacity() {
            // Arrange
            Room room = new Room(roomName, 10, userId);

            // Act & Assert
            assertThatThrownBy(() -> room.setCapacity(-5))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Room capacity must be greater than 0");
        }

        @Test
        @DisplayName("Should update capacity when value is valid")
        void shouldUpdateCapacityForValidValue() {
            // Arrange
            Room room = new Room(roomName, 10, userId);
            int newCapacity = 20;

            // Act
            room.setCapacity(newCapacity);

            // Assert
            assertThat(room.getCapacity()).isEqualTo(newCapacity);
        }
    }

    @Nested
    @DisplayName("Update Logic")
    class UpdateLogicTests {

        @Test
        @DisplayName("Should return false when new name is null")
        void shouldReturnFalseWhenNameIsNull() {
            // Arrange
            Room room = new Room(roomName, 10, userId);

            // Act
            boolean result = room.update(null, 20, userId);

            // Assert
            assertThat(result).isFalse();
        }

        @Test
        @DisplayName("Should update fields and metadata when data changes")
        void shouldUpdateFieldsWhenChanged() throws InterruptedException {
            // Arrange
            Room room = new Room(roomName, 10, userId);
            Instant originalTime = room.getUpdatedAt();

            RoomName newName = mock(RoomName.class);
            UserId newModifier = mock(UserId.class);
            int newCapacity = 100;

            // Short pause to ensure Instant.now() differs
            Thread.sleep(5);

            // Act
            boolean result = room.update(newName, newCapacity, newModifier);

            // Assert
            assertThat(result).as("Update should return true when changes occur").isTrue();
            assertThat(room.getName()).isEqualTo(newName);
            assertThat(room.getCapacity()).isEqualTo(newCapacity);
            assertThat(room.getUpdatedBy()).isEqualTo(newModifier);
            assertThat(room.getUpdatedAt()).as("Timestamp should be updated").isAfter(originalTime);
        }

        @Test
        @DisplayName("Should not update metadata when no changes are detected")
        void shouldNotUpdateWhenNoChanges() {
            // Arrange
            int capacity = 10;
            Room room = new Room(roomName, capacity, userId);
            Instant originalTime = room.getUpdatedAt();

            // Act
            // Re-sending same object and primitive value
            boolean result = room.update(roomName, capacity, userId);

            // Assert
            assertThat(result).as("Should return false if values are identical").isFalse();
            assertThat(room.getUpdatedAt()).as("Timestamp should remain unchanged").isEqualTo(originalTime);
        }

        @Test
        @DisplayName("Should only update modified fields")
        void shouldOnlyUpdateModifiedFields() {
            // Arrange
            // Case: Capacity changes, Name stays same
            Room room = new Room(roomName, 10, userId);
            int newCapacity = 50;

            // Act
            boolean result = room.update(roomName, newCapacity, userId);

            // Assert
            assertThat(result).isTrue();
            assertThat(room.getCapacity()).isEqualTo(newCapacity);
            assertThat(room.getName()).isEqualTo(roomName); // Unchanged
        }
    }

    @Nested
    @DisplayName("Equality & Identity")
    class EqualityTests {

        @Test
        @DisplayName("Should be equal based solely on ID")
        void shouldBeEqualBasedOnId() {
            // Arrange
            Room room1 = new Room();
            room1.setId(roomId);

            Room room2 = new Room();
            room2.setId(roomId);

            // Act & Assert
            assertThat(room1).isEqualTo(room2);
            assertThat(room1).hasSameHashCodeAs(room2);
        }

        @Test
        @DisplayName("Should not be equal if IDs differ")
        void shouldNotBeEqualIfIdsDiffer() {
            // Arrange
            Room room1 = new Room();
            room1.setId(roomId);

            Room room2 = new Room();
            room2.setId(mock(RoomId.class));

            // Act & Assert
            assertThat(room1).isNotEqualTo(room2);
        }
    }
}
