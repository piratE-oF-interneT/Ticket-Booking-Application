package com.kp.dto;

import lombok.*;
@Data @NoArgsConstructor @AllArgsConstructor
public class WalletHoldRequest {
    private Long bookingId;
    private Long userId;
    private Long eventId;
    private int seats;
    private Long amount; // cents
    private String idempotencyKey;
    private String holdExpiresAt; // ISO string
}
