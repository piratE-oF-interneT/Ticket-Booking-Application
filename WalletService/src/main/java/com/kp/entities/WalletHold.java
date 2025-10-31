package com.kp.entities;
import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name="wallet_holds", uniqueConstraints = @UniqueConstraint(columnNames = "idempotencyKey"))
@Getter @Setter @NoArgsConstructor
public class WalletHold {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable=false) private Long userId;
    @Column(nullable=false) private Long bookingId;
    @Column(nullable=false) private Long amount; // cents
    @Column(nullable=false) private String status; // HOLD, COMMITTED, REFUNDED
    @Column(nullable=true) private String idempotencyKey;
    @Column(nullable=false) private Instant createdAt = Instant.now();
}
