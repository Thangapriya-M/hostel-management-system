package com.hostelmanagement.service;

import com.hostelmanagement.entity.ResidentHistory;
import com.hostelmanagement.repository.ResidentHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ResidentHistoryService {

    private final ResidentHistoryRepository residentHistoryRepository;

    public List<ResidentHistory> getAllHistory() {
        return residentHistoryRepository.findAllByOrderByDateOfVacationDesc();
    }

    public Optional<ResidentHistory> getHistoryById(Long id) {
        return residentHistoryRepository.findById(id);
    }

    public List<ResidentHistory> getHistoryByResidentId(Long residentId) {
        return residentHistoryRepository.findByResidentId(residentId);
    }

    public List<ResidentHistory> getHistoryByEmail(String email) {
        return residentHistoryRepository.findByEmail(email);
    }

    public List<ResidentHistory> getHistoryByRoomNumber(String roomNumber) {
        return residentHistoryRepository.findByRoomNumber(roomNumber);
    }

    @Transactional
    public ResidentHistory saveHistory(ResidentHistory history) {
        return residentHistoryRepository.save(history);
    }

    @Transactional
    public void deleteHistory(Long id) {
        residentHistoryRepository.deleteById(id);
    }
}