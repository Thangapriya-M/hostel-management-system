package com.hostelmanagement.repository;

import com.hostelmanagement.entity.ResidentHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ResidentHistoryRepository extends JpaRepository<ResidentHistory, Long> {

    List<ResidentHistory> findByResidentId(Long residentId);

    List<ResidentHistory> findByEmail(String email);

    List<ResidentHistory> findByRoomNumber(String roomNumber);

    List<ResidentHistory> findAllByOrderByDateOfVacationDesc();
}