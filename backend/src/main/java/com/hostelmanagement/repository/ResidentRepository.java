package com.hostelmanagement.repository;

import com.hostelmanagement.entity.Resident;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ResidentRepository extends JpaRepository<Resident, Long> {

    Optional<Resident> findByEmail(String email);

    List<Resident> findByRoom_RoomId(Long roomId);

    boolean existsByEmail(String email);

    List<Resident> findByNameContainingIgnoreCase(String name);
}
