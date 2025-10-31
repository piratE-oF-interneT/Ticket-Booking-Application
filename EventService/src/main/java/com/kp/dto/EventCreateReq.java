package com.kp.dto;

import lombok.Data;
import java.time.Instant;

@Data
public class EventCreateReq {
    private String title;
    private String venue;
    private Instant startTime;
    private Instant endTime;
    private int totalSeats;
    private Integer bucketCount; // optional, default from config

    private Double price;

    private Double latitude;
    private Double longitude;
}

