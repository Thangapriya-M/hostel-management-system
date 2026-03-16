package com.hostelmanagement.controller;

import com.hostelmanagement.entity.Resident;
import com.hostelmanagement.service.ResidentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/residents")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class ResidentController {

    private final ResidentService residentService;

    // POST /api/residents/login
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(
            @RequestBody Map<String, String> loginRequest) {
        String email    = loginRequest.get("email");
        String password = loginRequest.get("password");
        Map<String, Object> response = new HashMap<>();
        try {
            boolean authenticated = residentService.authenticateResident(email, password);
            if (authenticated) {
                Optional<Resident> residentOpt = residentService.getResidentByEmail(email);
                if (residentOpt.isPresent()) {
                    Resident resident = residentOpt.get();
                    response.put("success",    true);
                    response.put("message",    "Login successful");
                    response.put("residentId", resident.getResidentId());
                    response.put("name",       resident.getName());
                    response.put("email",      resident.getEmail());
                    response.put("phone",      resident.getPhone());
                    response.put("roomNumber", resident.getRoom() != null ?
                            resident.getRoom().getRoomNumber() : null);
                    response.put("roomId",     resident.getRoom() != null ?
                            resident.getRoom().getRoomId() : null);
                    response.put("dateOfJoin", resident.getDateOfJoin() != null ?
                            resident.getDateOfJoin().toString() : null);
                    return ResponseEntity.ok(response);
                }
            }
            response.put("success", false);
            response.put("message", "Invalid email or password");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        } catch (RuntimeException e) {
            // Catches vacated account message
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Login failed");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // GET /api/residents
    @GetMapping
    public ResponseEntity<List<Resident>> getAllResidents() {
        return ResponseEntity.ok(residentService.getAllResidents());
    }

    // GET /api/residents/all — includes vacated
    @GetMapping("/all")
    public ResponseEntity<List<Resident>> getAllResidentsIncludingVacated() {
        return ResponseEntity.ok(residentService.getAllResidentsIncludingVacated());
    }

    // GET /api/residents/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Resident> getResidentById(@PathVariable Long id) {
        return residentService.getResidentById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // GET /api/residents/room/{roomId}
    @GetMapping("/room/{roomId}")
    public ResponseEntity<List<Resident>> getResidentsByRoomId(
            @PathVariable Long roomId) {
        return ResponseEntity.ok(residentService.getResidentsByRoomId(roomId));
    }

    // GET /api/residents/search?name=John
    @GetMapping("/search")
    public ResponseEntity<List<Resident>> searchResidents(@RequestParam String name) {
        return ResponseEntity.ok(residentService.searchResidentsByName(name));
    }

    // POST /api/residents
    @PostMapping
    public ResponseEntity<Resident> createResident(
            @Valid @RequestBody Resident resident,
            @RequestParam(required = false) Long roomId) {
        Resident created = residentService.createResident(resident, roomId);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // PUT /api/residents/{id}
    @PutMapping("/{id}")
    public ResponseEntity<Resident> updateResident(
            @PathVariable Long id,
            @Valid @RequestBody Resident resident,
            @RequestParam(required = false) Long roomId) {
        Resident updated = residentService.updateResident(id, resident, roomId);
        return ResponseEntity.ok(updated);
    }

    // PATCH /api/residents/{id}/vacate — Vacate resident
    @PatchMapping("/{id}/vacate")
    public ResponseEntity<Map<String, Object>> vacateResident(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, String> body) {
        String reason = body != null ? body.get("reason") : "Vacated by Admin";
        Resident vacated = residentService.vacateResident(id, reason);
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", vacated.getName() + " has been vacated successfully");
        response.put("dateOfVacation", vacated.getDateOfVacation().toString());
        return ResponseEntity.ok(response);
    }

    // DELETE /api/residents/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteResident(@PathVariable Long id) {
        residentService.deleteResident(id);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Resident deleted successfully");
        return ResponseEntity.ok(response);
    }
}