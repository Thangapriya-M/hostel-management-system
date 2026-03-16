package com.hostelmanagement.controller;

import com.hostelmanagement.entity.Complaint;
import com.hostelmanagement.service.ComplaintService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/complaints")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class ComplaintController {

    private final ComplaintService complaintService;

    // GET /api/complaints
    @GetMapping
    public ResponseEntity<List<Complaint>> getAllComplaints() {
        return ResponseEntity.ok(complaintService.getAllComplaints());
    }

    // GET /api/complaints/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Complaint> getComplaintById(@PathVariable Long id) {
        return complaintService.getComplaintById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // GET /api/complaints/resident/{residentId}
    @GetMapping("/resident/{residentId}")
    public ResponseEntity<List<Complaint>> getComplaintsByResidentId(@PathVariable Long residentId) {
        return ResponseEntity.ok(complaintService.getComplaintsByResidentId(residentId));
    }

    // GET /api/complaints/status/{status}
    @GetMapping("/status/{status}")
    public ResponseEntity<List<Complaint>> getComplaintsByStatus(@PathVariable Complaint.ComplaintStatus status) {
        return ResponseEntity.ok(complaintService.getComplaintsByStatus(status));
    }

    // POST /api/complaints?residentId=1
    @PostMapping
    public ResponseEntity<Complaint> createComplaint(
            @Valid @RequestBody Complaint complaint,
            @RequestParam Long residentId) {
        Complaint created = complaintService.createComplaint(complaint, residentId);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // PUT /api/complaints/{id}
    @PutMapping("/{id}")
    public ResponseEntity<Complaint> updateComplaint(
            @PathVariable Long id,
            @Valid @RequestBody Complaint complaint) {
        Complaint updated = complaintService.updateComplaint(id, complaint);
        return ResponseEntity.ok(updated);
    }

    // PATCH /api/complaints/{id}/status
    @PatchMapping("/{id}/status")
    public ResponseEntity<Complaint> updateComplaintStatus(
            @PathVariable Long id,
            @RequestParam Complaint.ComplaintStatus status) {
        Complaint updated = complaintService.updateComplaintStatus(id, status);
        return ResponseEntity.ok(updated);
    }

    // DELETE /api/complaints/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteComplaint(@PathVariable Long id) {
        complaintService.deleteComplaint(id);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Complaint deleted successfully");
        return ResponseEntity.ok(response);
    }
}
