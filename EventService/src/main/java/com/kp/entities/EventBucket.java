package com.kp.entities;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "event_buckets", uniqueConstraints = @UniqueConstraint(columnNames = {"event_id","bucket_index"}))
@Getter @Setter @NoArgsConstructor
public class EventBucket {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;

    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    @Column(name = "bucket_index", nullable = false) private int bucketIndex;
    @Column(nullable = false) private int totalSeats;
    @Column(nullable = false) private int seatsLeft;
    @Column(nullable = false) private Instant createdAt = Instant.now();
}

