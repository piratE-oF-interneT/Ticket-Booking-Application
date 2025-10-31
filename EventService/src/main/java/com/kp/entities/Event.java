package com.kp.entities;


import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.List;

@Entity
@Table(name = "events")
@Getter @Setter @NoArgsConstructor
public class Event {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false) private String title;
    private String venue;
    private Instant startTime;
    private Instant endTime;
    @Column(nullable = false) private int totalSeats;
    @Column(nullable = false) private int bucketCount;
    @Column(nullable = false) private Instant createdAt = Instant.now();

    @OneToMany(mappedBy = "event", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<EventBucket> buckets;

    private Double price;

    private Double latitude;

    private Double longitude;

}

