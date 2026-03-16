package com.hostelmanagement.controller;

import com.hostelmanagement.entity.ResidentHistory;
import com.hostelmanagement.service.ResidentHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/resident-history")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class ResidentHistoryController {

    private final ResidentHistoryService residentHistoryService;

    // GET /api/resident-history
    @GetMapping
    public ResponseEntity<List<ResidentHistory>> getAllHistory() {
        return ResponseEntity.ok(residentHistoryService.getAllHistory());
    }

    // GET /api/resident-history/{id}
    @GetMapping("/{id}")
    public ResponseEntity<ResidentHistory> getHistoryById(@PathVariable Long id) {
        return residentHistoryService.getHistoryById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // GET /api/resident-history/resident/{residentId}
    @GetMapping("/resident/{residentId}")
    public ResponseEntity<List<ResidentHistory>> getHistoryByResidentId(
            @PathVariable Long residentId) {
        return ResponseEntity.ok(
                residentHistoryService.getHistoryByResidentId(residentId));
    }

    // GET /api/resident-history/room/{roomNumber}
    @GetMapping("/room/{roomNumber}")
    public ResponseEntity<List<ResidentHistory>> getHistoryByRoom(
            @PathVariable String roomNumber) {
        return ResponseEntity.ok(
                residentHistoryService.getHistoryByRoomNumber(roomNumber));
    }

    // DELETE /api/resident-history/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteHistory(@PathVariable Long id) {
        residentHistoryService.deleteHistory(id);
        return ResponseEntity.noContent().build();
    }
}