package com.kp.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
@Data @AllArgsConstructor
public class BookingDto {
    private Long id;
    private Long userId;
    private Long eventId;
    private int seats;
    private Long amount;
    private String status;
    private String idempotencyKey;
}
