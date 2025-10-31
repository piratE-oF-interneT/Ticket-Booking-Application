package com.kp.events;

import lombok.*;
@Data @NoArgsConstructor @AllArgsConstructor
public class WalletEvent {
    private String type; // hold.success | hold.failed | commit.success | refund.success
    private Long bookingId;
    private Long userId;
    private Long holdId;
    private Long amount;
    private String idempotencyKey;
    private String reason;
}
