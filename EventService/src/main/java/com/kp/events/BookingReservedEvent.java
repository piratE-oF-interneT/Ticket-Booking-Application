package com.kp.events;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookingReservedEvent {
    private Long bookingId;
    private Long eventId;
    private Long userId;
    private Integer seats;
    private Long amount; // cents
}
