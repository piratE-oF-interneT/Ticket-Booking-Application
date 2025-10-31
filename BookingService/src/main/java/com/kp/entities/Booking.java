package com.kp.entities;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "bookings", uniqueConstraints = @UniqueConstraint(columnNames = "idempotencyKey"))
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
    @Column(nullable=false) private Instant createdAt = Instant.now();
    @Column(nullable=false) private Instant updatedAt = Instant.now();
}
