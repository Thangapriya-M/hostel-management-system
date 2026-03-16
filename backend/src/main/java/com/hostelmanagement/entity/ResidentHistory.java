package com.hostelmanagement.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "resident_history")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResidentHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "history_id")
    private Long historyId;

    @Column(name = "resident_id")
    private Long residentId;

    @Column(name = "name")
    private String name;

    @Column(name = "phone")
    private String phone;

    @Column(name = "email")
    private String email;

    @Column(name = "room_number")
    private String roomNumber;

    @Column(name = "date_of_join")
    private LocalDateTime dateOfJoin;

    @Column(name = "date_of_vacation")
    private LocalDateTime dateOfVacation;

    @Column(name = "vacated_by")
    private String vacatedBy;

    @Column(name = "reason")
    private String reason;
}