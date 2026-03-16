package com.hostelmanagement.repository;

import com.hostelmanagement.entity.Complaint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ComplaintRepository extends JpaRepository<Complaint, Long> {

    List<Complaint> findByResident_ResidentId(Long residentId);

    List<Complaint> findByComplaintStatus(Complaint.ComplaintStatus status);

    List<Complaint> findByResident_ResidentIdAndComplaintStatus(Long residentId, Complaint.ComplaintStatus status);
}
