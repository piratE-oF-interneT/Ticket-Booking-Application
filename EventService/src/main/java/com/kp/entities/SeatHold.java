package com.kp.entities;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "seat_holds", uniqueConstraints = @UniqueConstraint(columnNames = "bookingId"))
@Getter @Setter @NoArgsConstructor
public class SeatHold {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false) private Long bookingId;
    @Column(nullable = false) private Long eventId;
    @Column(nullable = false) private int seats;
    @Column(nullable = false) private int bucketIndex;
    @Column(nullable = false) private Instant expiresAt;
    @Column(nullable = false) private Instant createdAt = Instant.now();
}

