package com.kp.entities;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "booking_events")
@Getter @Setter @NoArgsConstructor
public class BookingEvent {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private Long bookingId;
    @Column(nullable = false) private String eventType;
    @Lob private String payload;
    @Column(nullable = false) private Instant createdAt = Instant.now();
}

