package com.hostelmanagement.service;

import com.hostelmanagement.entity.Complaint;
import com.hostelmanagement.entity.Resident;
import com.hostelmanagement.repository.ComplaintRepository;
import com.hostelmanagement.repository.ResidentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ComplaintService Unit Tests")
class ComplaintServiceTest {

    @Mock  private ComplaintRepository complaintRepository;
    @Mock  private ResidentRepository  residentRepository;
    @InjectMocks private ComplaintService complaintService;

    private Resident resident;
    private Complaint complaint;

    @BeforeEach
    void setUp() {
        resident = Resident.builder()
                .residentId(1L)
                .name("Arjun Singh")
                .email("arjun@test.com")
                .phone("9988776655")
                .build();

        complaint = Complaint.builder()
                .complaintId(1L)
                .resident(resident)
                .complaintDescription("Water leakage in bathroom.")
                .complaintStatus(Complaint.ComplaintStatus.OPEN)
                .createdDate(LocalDate.now())
                .build();
    }

    @Test
    @DisplayName("getAllComplaints returns list from repository")
    void getAllComplaints() {
        when(complaintRepository.findAll()).thenReturn(List.of(complaint));
        assertThat(complaintService.getAllComplaints()).hasSize(1);
    }

    @Test
    @DisplayName("createComplaint assigns OPEN status and today's date")
    void createComplaint_success() {
        Complaint newComplaint = Complaint.builder()
                .complaintDescription("WiFi not working.")
                .build();
        when(residentRepository.findById(1L)).thenReturn(Optional.of(resident));
        when(complaintRepository.save(any(Complaint.class))).thenAnswer(inv -> inv.getArgument(0));

        Complaint result = complaintService.createComplaint(newComplaint, 1L);

        assertThat(result.getComplaintStatus()).isEqualTo(Complaint.ComplaintStatus.OPEN);
        assertThat(result.getCreatedDate()).isEqualTo(LocalDate.now());
        assertThat(result.getResident()).isEqualTo(resident);
    }

    @Test
    @DisplayName("createComplaint throws when resident not found")
    void createComplaint_residentNotFound() {
        when(residentRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> complaintService.createComplaint(complaint, 404L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("not found");
    }

    @Test
    @DisplayName("updateComplaintStatus updates correctly")
    void updateComplaintStatus_success() {
        when(complaintRepository.findById(1L)).thenReturn(Optional.of(complaint));
        when(complaintRepository.save(any(Complaint.class))).thenAnswer(inv -> inv.getArgument(0));

        Complaint result = complaintService.updateComplaintStatus(1L, Complaint.ComplaintStatus.RESOLVED);

        assertThat(result.getComplaintStatus()).isEqualTo(Complaint.ComplaintStatus.RESOLVED);
    }

    @Test
    @DisplayName("getComplaintsByStatus returns filtered list")
    void getComplaintsByStatus() {
        when(complaintRepository.findByComplaintStatus(Complaint.ComplaintStatus.OPEN))
                .thenReturn(List.of(complaint));

        List<Complaint> result = complaintService.getComplaintsByStatus(Complaint.ComplaintStatus.OPEN);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getComplaintStatus()).isEqualTo(Complaint.ComplaintStatus.OPEN);
    }

    @Test
    @DisplayName("deleteComplaint removes from repository")
    void deleteComplaint_success() {
        when(complaintRepository.findById(1L)).thenReturn(Optional.of(complaint));
        complaintService.deleteComplaint(1L);
        verify(complaintRepository).delete(complaint);
    }
}
