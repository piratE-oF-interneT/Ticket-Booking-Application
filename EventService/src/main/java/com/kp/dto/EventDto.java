package com.kp.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data @AllArgsConstructor
public class EventDto {
    private Long id;
    private String title;
    private String venue;
    private int totalSeats;
    private int bucketCount;

    private Double latitude;
    private Double longitude;
}

