package com.kp.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
@Data @AllArgsConstructor
public class WalletHoldRequest {
    private Long bookingId;
    private Long userId;
    private Long eventId;
    private int seats;
    private Long amount;
    private String idempotencyKey;
    private String holdExpiresAt; // ISO
}
