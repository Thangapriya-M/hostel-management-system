package com.hostelmanagement.service;

import com.hostelmanagement.entity.Resident;
import com.hostelmanagement.entity.ResidentHistory;
import com.hostelmanagement.entity.Room;
import com.hostelmanagement.repository.ResidentHistoryRepository;
import com.hostelmanagement.repository.ResidentRepository;
import com.hostelmanagement.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ResidentService {

    private final ResidentRepository        residentRepository;
    private final RoomRepository            roomRepository;
    private final ResidentHistoryRepository residentHistoryRepository;

    public List<Resident> getAllResidents() {
        return residentRepository.findAll()
                .stream()
                .filter(r -> r.getIsActive() == null || r.getIsActive())
                .collect(Collectors.toList());
    }

    public List<Resident> getAllResidentsIncludingVacated() {
        return residentRepository.findAll();
    }

    public Optional<Resident> getResidentById(Long id) {
        return residentRepository.findById(id);
    }

    public List<Resident> getResidentsByRoomId(Long roomId) {
        return residentRepository.findByRoom_RoomId(roomId);
    }

    public List<Resident> searchResidentsByName(String name) {
        return residentRepository.findByNameContainingIgnoreCase(name)
                .stream()
                .filter(r -> r.getIsActive() == null || r.getIsActive())
                .collect(Collectors.toList());
    }

    // ── Login — blocked for vacated residents ─────────────────
    public boolean authenticateResident(String email, String password) {
        Optional<Resident> residentOpt = residentRepository.findByEmail(email);
        if (residentOpt.isEmpty()) return false;
        Resident resident = residentOpt.get();
        // Block login if vacated
        if (resident.getIsActive() != null && !resident.getIsActive()) {
            throw new RuntimeException("Your account has been deactivated. You have been vacated from the hostel. Please contact admin.");
        }
        return password.equals(resident.getPassword());
    }

    public Optional<Resident> getResidentByEmail(String email) {
        return residentRepository.findByEmail(email);
    }

    // ── Update room status based on capacity ──────────────────
    private void updateRoomStatus(Room room) {
        if (room == null) return;
        long count = residentRepository.findByRoom_RoomId(room.getRoomId())
                .stream()
                .filter(r -> r.getIsActive() == null || r.getIsActive())
                .count();
        if (count >= room.getCapacity()) {
            room.setAvailabilityStatus(Room.AvailabilityStatus.OCCUPIED);
        } else {
            if (room.getAvailabilityStatus() != Room.AvailabilityStatus.MAINTENANCE) {
                room.setAvailabilityStatus(Room.AvailabilityStatus.AVAILABLE);
            }
        }
        roomRepository.save(room);
    }

    @Transactional
    public Resident createResident(Resident resident, Long roomId) {
        if (residentRepository.existsByEmail(resident.getEmail())) {
            throw new RuntimeException("Resident with email " +
                    resident.getEmail() + " already exists");
        }
        if (resident.getPassword() == null || resident.getPassword().isEmpty()) {
            resident.setPassword("resident123");
        }
        resident.setIsActive(true);
        resident.setDateOfJoin(LocalDateTime.now());

        if (roomId != null) {
            Room room = roomRepository.findById(roomId)
                    .orElseThrow(() -> new RuntimeException(
                            "Room not found with id: " + roomId));
            if (room.getAvailabilityStatus() == Room.AvailabilityStatus.MAINTENANCE) {
                throw new RuntimeException("Room " + room.getRoomNumber() +
                        " is under maintenance");
            }
            long currentCount = residentRepository
                    .findByRoom_RoomId(roomId)
                    .stream()
                    .filter(r -> r.getIsActive() == null || r.getIsActive())
                    .count();
            if (currentCount >= room.getCapacity()) {
                throw new RuntimeException("Room " + room.getRoomNumber() +
                        " is already at full capacity (" +
                        room.getCapacity() + "/" + room.getCapacity() + ")");
            }
            resident.setRoom(room);
            Resident saved = residentRepository.save(resident);
            updateRoomStatus(room);
            return saved;
        }
        return residentRepository.save(resident);
    }

    @Transactional
    public Resident updateResident(Long id, Resident residentDetails, Long roomId) {
        Resident resident = residentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Resident not found with id: " + id));
        Room oldRoom = resident.getRoom();

        resident.setName(residentDetails.getName());
        resident.setPhone(residentDetails.getPhone());
        resident.setEmail(residentDetails.getEmail());
        if (residentDetails.getPassword() != null &&
                !residentDetails.getPassword().isEmpty()) {
            resident.setPassword(residentDetails.getPassword());
        }

        if (roomId != null) {
            Room newRoom = roomRepository.findById(roomId)
                    .orElseThrow(() -> new RuntimeException(
                            "Room not found with id: " + roomId));
            if (oldRoom == null || !oldRoom.getRoomId().equals(roomId)) {
                long currentCount = residentRepository
                        .findByRoom_RoomId(roomId)
                        .stream()
                        .filter(r -> r.getIsActive() == null || r.getIsActive())
                        .count();
                if (currentCount >= newRoom.getCapacity()) {
                    throw new RuntimeException("Room " + newRoom.getRoomNumber() +
                            " is already at full capacity");
                }
            }
            resident.setRoom(newRoom);
        } else {
            resident.setRoom(null);
        }

        Resident saved = residentRepository.save(resident);
        if (oldRoom != null) updateRoomStatus(oldRoom);
        if (resident.getRoom() != null) updateRoomStatus(resident.getRoom());
        return saved;
    }

    // ── Vacate resident ───────────────────────────────────────
    @Transactional
    public Resident vacateResident(Long id, String reason) {
        Resident resident = residentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Resident not found with id: " + id));

        Room room = resident.getRoom();

        // Save to history before vacating
        ResidentHistory history = ResidentHistory.builder()
                .residentId(resident.getResidentId())
                .name(resident.getName())
                .phone(resident.getPhone())
                .email(resident.getEmail())
                .roomNumber(room != null ? room.getRoomNumber() : "Not Assigned")
                .dateOfJoin(resident.getDateOfJoin())
                .dateOfVacation(LocalDateTime.now())
                .vacatedBy("Admin")
                .reason(reason != null ? reason : "Vacated by Admin")
                .build();
        residentHistoryRepository.save(history);

        // Mark as inactive — login will be blocked
        resident.setIsActive(false);
        resident.setDateOfVacation(LocalDateTime.now());
        resident.setRoom(null);
        resident.setPassword("VACATED_" + System.currentTimeMillis());

        Resident saved = residentRepository.save(resident);

        // Free up the room
        if (room != null) updateRoomStatus(room);

        return saved;
    }

    @Transactional
    public void deleteResident(Long id) {
        Resident resident = residentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Resident not found with id: " + id));
        Room room = resident.getRoom();
        residentRepository.delete(resident);
        if (room != null) updateRoomStatus(room);
    }
}