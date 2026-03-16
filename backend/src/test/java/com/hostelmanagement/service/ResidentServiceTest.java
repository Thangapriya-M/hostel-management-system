package com.hostelmanagement.service;

import com.hostelmanagement.entity.Resident;
import com.hostelmanagement.entity.Room;
import com.hostelmanagement.repository.ResidentRepository;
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
@DisplayName("ResidentService Unit Tests")
class ResidentServiceTest {

    @Mock  private ResidentRepository residentRepository;
    @Mock  private RoomRepository     roomRepository;
    @InjectMocks private ResidentService residentService;

    private Room     room;
    private Resident resident;

    @BeforeEach
    void setUp() {
        room = Room.builder()
                .roomId(1L)
                .roomNumber("B-201")
                .capacity(2)
                .availabilityStatus(Room.AvailabilityStatus.AVAILABLE)
                .build();

        resident = Resident.builder()
                .residentId(1L)
                .name("Ravi Kumar")
                .email("ravi@test.com")
                .phone("9876543210")
                .build();
    }

    @Test
    @DisplayName("getAllResidents returns all from repository")
    void getAllResidents() {
        when(residentRepository.findAll()).thenReturn(List.of(resident));
        assertThat(residentService.getAllResidents()).hasSize(1);
    }

    @Test
    @DisplayName("createResident without roomId saves resident successfully")
    void createResident_noRoom_success() {
        when(residentRepository.existsByEmail("ravi@test.com")).thenReturn(false);
        when(residentRepository.save(resident)).thenReturn(resident);

        Resident result = residentService.createResident(resident, null);
        assertThat(result.getName()).isEqualTo("Ravi Kumar");
        verify(roomRepository, never()).findById(anyLong());
    }

    @Test
    @DisplayName("createResident with roomId assigns room and marks it OCCUPIED")
    void createResident_withRoom_success() {
        when(residentRepository.existsByEmail("ravi@test.com")).thenReturn(false);
        when(roomRepository.findById(1L)).thenReturn(Optional.of(room));
        when(residentRepository.save(any(Resident.class))).thenAnswer(inv -> inv.getArgument(0));

        Resident result = residentService.createResident(resident, 1L);

        assertThat(result.getRoom()).isEqualTo(room);
        assertThat(room.getAvailabilityStatus()).isEqualTo(Room.AvailabilityStatus.OCCUPIED);
        verify(roomRepository).save(room);
    }

    @Test
    @DisplayName("createResident throws on duplicate email")
    void createResident_duplicateEmail_throws() {
        when(residentRepository.existsByEmail("ravi@test.com")).thenReturn(true);

        assertThatThrownBy(() -> residentService.createResident(resident, null))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("ravi@test.com");
    }

    @Test
    @DisplayName("createResident throws when assigned room is not AVAILABLE")
    void createResident_roomNotAvailable_throws() {
        room.setAvailabilityStatus(Room.AvailabilityStatus.OCCUPIED);
        when(residentRepository.existsByEmail("ravi@test.com")).thenReturn(false);
        when(roomRepository.findById(1L)).thenReturn(Optional.of(room));

        assertThatThrownBy(() -> residentService.createResident(resident, 1L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("not available");
    }

    @Test
    @DisplayName("deleteResident removes from repository")
    void deleteResident_success() {
        when(residentRepository.findById(1L)).thenReturn(Optional.of(resident));
        residentService.deleteResident(1L);
        verify(residentRepository).delete(resident);
    }
}
