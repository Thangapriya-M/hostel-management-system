package com.hostelmanagement.controller;

import com.hostelmanagement.entity.Resident;
import com.hostelmanagement.repository.PaymentRepository;
import com.hostelmanagement.repository.ResidentRepository;
import com.hostelmanagement.repository.RoomRepository;
import com.hostelmanagement.entity.Payment;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/notifications")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class NotificationController {

    private final ResidentRepository  residentRepository;
    private final RoomRepository      roomRepository;
    private final PaymentRepository   paymentRepository;
    private final JavaMailSender      mailSender;

    // POST /api/notifications/send
    @PostMapping("/send")
    public ResponseEntity<Map<String, Object>> sendNotification(
            @RequestBody Map<String, Object> request) {

        String subject      = (String) request.get("subject");
        String message      = (String) request.get("message");
        String type         = (String) request.get("type");         // ALL / ROOM / PAYMENT_PENDING
        String filterValue  = (String) request.get("filterValue"); // room number if type=ROOM

        Map<String, Object> response = new HashMap<>();

        try {
            List<Resident> recipients = new ArrayList<>();

            // ── Filter recipients ────────────────────────────────
            if ("ALL".equals(type)) {
                recipients = residentRepository.findAll();

            } else if ("ROOM".equals(type) && filterValue != null) {
                recipients = residentRepository.findAll().stream()
                        .filter(r -> r.getRoom() != null &&
                                r.getRoom().getRoomNumber().equalsIgnoreCase(filterValue))
                        .collect(Collectors.toList());

            } else if ("PAYMENT_PENDING".equals(type)) {
                List<Payment> pendingPayments = paymentRepository
                        .findByPaymentStatus(Payment.PaymentStatus.PENDING);
                Set<Long> pendingResidentIds = pendingPayments.stream()
                        .map(p -> p.getResident().getResidentId())
                        .collect(Collectors.toSet());
                recipients = residentRepository.findAll().stream()
                        .filter(r -> pendingResidentIds.contains(r.getResidentId()))
                        .collect(Collectors.toList());
            }

            if (recipients.isEmpty()) {
                response.put("success", false);
                response.put("message", "No residents found for the selected filter");
                return ResponseEntity.ok(response);
            }

            // ── Send emails ──────────────────────────────────────
            int successCount = 0;
            int failCount    = 0;
            List<String> sentTo = new ArrayList<>();

            for (Resident resident : recipients) {
                try {
                    SimpleMailMessage mail = new SimpleMailMessage();
                    mail.setTo(resident.getEmail());
                    mail.setSubject(subject);
                    mail.setText(
                        "Dear " + resident.getName() + ",\n\n" +
                        message + "\n\n" +
                        "-----------------------------------\n" +
                        "This is an official notification from\n" +
                        "Hostel Management System.\n" +
                        "Please do not reply to this email.\n" +
                        "-----------------------------------"
                    );
                    mailSender.send(mail);
                    successCount++;
                    sentTo.add(resident.getName() + " (" + resident.getEmail() + ")");
                    System.out.println("Notification sent to: " + resident.getEmail());
                } catch (Exception e) {
                    failCount++;
                    System.err.println("Failed to send to " + resident.getEmail() + ": " + e.getMessage());
                }
            }

            response.put("success",      true);
            response.put("message",      "Notification sent to " + successCount + " resident(s)");
            response.put("successCount", successCount);
            response.put("failCount",    failCount);
            response.put("sentTo",       sentTo);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to send notification: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    // GET /api/notifications/rooms — get all room numbers for filter dropdown
    @GetMapping("/rooms")
    public ResponseEntity<List<String>> getAllRoomNumbers() {
        List<String> rooms = roomRepository.findAll().stream()
                .map(r -> r.getRoomNumber())
                .sorted()
                .collect(Collectors.toList());
        return ResponseEntity.ok(rooms);
    }
}