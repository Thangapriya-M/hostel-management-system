package com.hostelmanagement.service;

import com.hostelmanagement.entity.Complaint;
import com.hostelmanagement.entity.Resident;
import com.hostelmanagement.repository.ComplaintRepository;
import com.hostelmanagement.repository.ResidentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final ResidentRepository  residentRepository;
    private final JavaMailSender      mailSender;

    public List<Complaint> getAllComplaints() {
        return complaintRepository.findAll();
    }

    public Optional<Complaint> getComplaintById(Long id) {
        return complaintRepository.findById(id);
    }

    public List<Complaint> getComplaintsByResidentId(Long residentId) {
        return complaintRepository.findByResident_ResidentId(residentId);
    }

    public List<Complaint> getComplaintsByStatus(Complaint.ComplaintStatus status) {
        return complaintRepository.findByComplaintStatus(status);
    }

    @Transactional
    public Complaint createComplaint(Complaint complaint, Long residentId) {
        Resident resident = residentRepository.findById(residentId)
                .orElseThrow(() -> new RuntimeException("Resident not found with id: " + residentId));
        complaint.setResident(resident);
        if (complaint.getCreatedDate() == null) {
            complaint.setCreatedDate(LocalDate.now());
        }
        complaint.setComplaintStatus(Complaint.ComplaintStatus.OPEN);
        return complaintRepository.save(complaint);
    }

    @Transactional
    public Complaint updateComplaintStatus(Long id, Complaint.ComplaintStatus status) {
        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Complaint not found with id: " + id));
        complaint.setComplaintStatus(status);
        Complaint saved = complaintRepository.save(complaint);
        if (status == Complaint.ComplaintStatus.RESOLVED) {
            sendResolutionEmail(saved);
        }
        return saved;
    }

    @Transactional
    public Complaint updateComplaint(Long id, Complaint complaintDetails) {
        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Complaint not found with id: " + id));
        complaint.setComplaintDescription(complaintDetails.getComplaintDescription());
        complaint.setComplaintStatus(complaintDetails.getComplaintStatus());
        Complaint saved = complaintRepository.save(complaint);
        if (complaintDetails.getComplaintStatus() == Complaint.ComplaintStatus.RESOLVED) {
            sendResolutionEmail(saved);
        }
        return saved;
    }

    @Transactional
    public void deleteComplaint(Long id) {
        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Complaint not found with id: " + id));
        complaintRepository.delete(complaint);
    }

    private void sendResolutionEmail(Complaint complaint) {
        try {
            String toEmail      = complaint.getResident().getEmail();
            String residentName = complaint.getResident().getName();
            String description  = complaint.getComplaintDescription();

            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("✅ Your Complaint Has Been Resolved - Hostel Management");
            message.setText(
                "Dear " + residentName + ",\n\n" +
                "Great news! Your complaint has been RESOLVED by our admin team.\n\n" +
                "Complaint Details:\n" +
                "-------------------\n" +
                "Description : " + description + "\n" +
                "Status      : RESOLVED\n" +
                "Date        : " + LocalDate.now() + "\n\n" +
                "If you have any further issues, please raise a new complaint\n" +
                "through your Resident Portal.\n\n" +
                "Thank you for your patience!\n\n" +
                "Best Regards,\n" +
                "Hostel Management Team"
            );
            mailSender.send(message);
            System.out.println("✅ Resolution email sent to: " + toEmail);
        } catch (Exception e) {
            System.err.println("❌ Failed to send email: " + e.getMessage());
        }
    }
}