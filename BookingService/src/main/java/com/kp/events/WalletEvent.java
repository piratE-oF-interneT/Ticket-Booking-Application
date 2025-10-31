package com.kp.events;

import lombok.*;
@Data @NoArgsConstructor @AllArgsConstructor
public class WalletEvent {
    private String type; // "hold.success" | "hold.failed"
    private Long bookingId;
    private Long userId;
    private Long holdId; // present on success
    private Long amount;
    private String reason;
}
