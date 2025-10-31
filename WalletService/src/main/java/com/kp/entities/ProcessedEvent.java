package com.kp.entities;
import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name="processed_events", uniqueConstraints = @UniqueConstraint(columnNames = {"idempotencyKey","topic"}))
@Getter @Setter @NoArgsConstructor
public class ProcessedEvent {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable=false) private String idempotencyKey;
    @Column(nullable=false) private String topic;
    @Column(nullable=false) private Instant processedAt = Instant.now();
}
