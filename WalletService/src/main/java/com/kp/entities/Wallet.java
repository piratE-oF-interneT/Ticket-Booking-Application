package com.kp.entities;
import jakarta.persistence.*;
import lombok.*;
@Entity @Table(name="wallets")
@Getter @Setter @NoArgsConstructor
public class Wallet {
    @Id private Long userId;          // one row per user
    @Column(nullable=false) private Long balance; // cents
}
