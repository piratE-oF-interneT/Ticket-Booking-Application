package com.kp.dto;

import lombok.Data;
import jakarta.validation.constraints.*;

@Data
public class CreateBookingReq {
    private Long userId;

    private Long eventId;
    private int seats;
    private Long amount; // cents

    private String idempotencyKey;
}
