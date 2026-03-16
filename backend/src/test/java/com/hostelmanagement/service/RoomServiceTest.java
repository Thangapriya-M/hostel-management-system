package com.hostelmanagement.service;

import com.hostelmanagement.entity.Room;
import com.hostelmanagement.repository.RoomRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("RoomService Unit Tests")
class RoomServiceTest {

    @Mock  private RoomRepository roomRepository;
    @InjectMocks private RoomService roomService;

    private Room sampleRoom;

    @BeforeEach
    void setUp() {
        sampleRoom = Room.builder()
                .roomId(1L)
                .roomNumber("A-101")
                .capacity(2)
                .availabilityStatus(Room.AvailabilityStatus.AVAILABLE)
                .build();
    }

    @Test
    @DisplayName("getAllRooms returns all rooms from repository")
    void getAllRooms_returnsAll() {
        when(roomRepository.findAll()).thenReturn(List.of(sampleRoom));

        List<Room> result = roomService.getAllRooms();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getRoomNumber()).isEqualTo("A-101");
        verify(roomRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("getRoomById returns room when found")
    void getRoomById_found() {
        when(roomRepository.findById(1L)).thenReturn(Optional.of(sampleRoom));

        Optional<Room> result = roomService.getRoomById(1L);

        assertThat(result).isPresent();
        assertThat(result.get().getRoomId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("getRoomById returns empty when not found")
    void getRoomById_notFound() {
        when(roomRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<Room> result = roomService.getRoomById(99L);

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("createRoom saves and returns new room")
    void createRoom_success() {
        when(roomRepository.existsByRoomNumber("A-101")).thenReturn(false);
        when(roomRepository.save(sampleRoom)).thenReturn(sampleRoom);

        Room created = roomService.createRoom(sampleRoom);

        assertThat(created.getRoomNumber()).isEqualTo("A-101");
        verify(roomRepository).save(sampleRoom);
    }

    @Test
    @DisplayName("createRoom throws when room number already exists")
    void createRoom_duplicateRoomNumber_throwsException() {
        when(roomRepository.existsByRoomNumber("A-101")).thenReturn(true);

        assertThatThrownBy(() -> roomService.createRoom(sampleRoom))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("A-101");
    }

    @Test
    @DisplayName("deleteRoom removes room when found")
    void deleteRoom_success() {
        when(roomRepository.findById(1L)).thenReturn(Optional.of(sampleRoom));

        roomService.deleteRoom(1L);

        verify(roomRepository).delete(sampleRoom);
    }

    @Test
    @DisplayName("deleteRoom throws when room not found")
    void deleteRoom_notFound_throws() {
        when(roomRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> roomService.deleteRoom(999L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("not found");
    }

    @Test
    @DisplayName("updateRoomStatus changes status correctly")
    void updateRoomStatus_success() {
        when(roomRepository.findById(1L)).thenReturn(Optional.of(sampleRoom));
        when(roomRepository.save(any(Room.class))).thenAnswer(inv -> inv.getArgument(0));

        Room updated = roomService.updateRoomStatus(1L, Room.AvailabilityStatus.MAINTENANCE);

        assertThat(updated.getAvailabilityStatus()).isEqualTo(Room.AvailabilityStatus.MAINTENANCE);
    }
}
