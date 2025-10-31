package com.kp.user_service.dto;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;


@Getter @Setter @NoArgsConstructor
@AllArgsConstructor
public class Booking {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable=false) private Long userId;
    @Column(nullable=false) private Long eventId;
    @Column(nullable=false) private int seats;
    @Column(nullable=false) private Long amount;
    @Column(nullable=false) private String status; // PENDING, CONFIRMED, FAILED, CANCELLED
    @Column(nullable=false, unique=true) private String idempotencyKey;
    @Column(nullable=false) private Instant createdAt;
    @Column(nullable=false) private Instant updatedAt;
}
