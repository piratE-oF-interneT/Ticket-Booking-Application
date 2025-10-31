package com.kp.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "EventService")
public interface EventClient {
    @PostMapping("/api/events/{id}/reserve")
    void reserve(
            @PathVariable("id") Long eventId,
            @RequestParam("bookingId") Long bookingId,
            @RequestParam("seats") int seats,
            @RequestParam("expiresAt") String expiresAtIso,
            @RequestParam("userId") Long userId,
            @RequestParam("amount") Long amount,
            @RequestParam(value = "idempotencyKey", required = false) String idempotencyKey
    );

    @PostMapping("/api/events/release-by-booking")
    void releaseByBooking(@RequestParam("bookingId") Long bookingId);
}
