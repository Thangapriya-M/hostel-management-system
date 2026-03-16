package com.hostelmanagement.dto;

import com.hostelmanagement.entity.Complaint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ComplaintDTO {

    private Long complaintId;

    @NotNull(message = "Resident ID is required")
    private Long residentId;

    private String residentName;

    @NotBlank(message = "Description is required")
    private String complaintDescription;

    private Complaint.ComplaintStatus complaintStatus;

    private LocalDate createdDate;
}
