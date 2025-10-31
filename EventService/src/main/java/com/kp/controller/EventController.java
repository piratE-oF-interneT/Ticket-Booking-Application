package com.kp.controller;

import com.kp.dto.EventCreateReq;
import com.kp.dto.EventDto;
import com.kp.entities.Event;
import com.kp.service.EventService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
public class EventController {
    private final EventService svc;

    @PostMapping
    public ResponseEntity<EventDto> create(@RequestBody EventCreateReq req) {
        Event e = svc.createEvent(req);
        return ResponseEntity.ok(new EventDto(e.getId(), e.getTitle(), e.getVenue(), e.getTotalSeats(), e.getBucketCount() , e.getLatitude(),e.getLongitude()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable Long id) {
        return svc.findById(id).map(e -> ResponseEntity.ok(new EventDto(e.getId(), e.getTitle(), e.getVenue(), e.getTotalSeats(), e.getBucketCount(),e.getLatitude(),e.getLongitude())))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/reserve")
    public ResponseEntity<?> reserve(
            @PathVariable Long id,
            @RequestParam("bookingId") Long bookingId,
            @RequestParam("seats") int seats,
            @RequestParam("expiresAt") String expiresAtIso,
            @RequestParam("userId") Long userId,
            @RequestParam(value="idempotencyKey", required=false) String idempotencyKey,
            @RequestParam("amount") Long amount) {

        Instant expiresAt = Instant.parse(expiresAtIso);
        boolean ok = svc.reserveWithBuckets(bookingId, id, seats, expiresAt, userId, amount, idempotencyKey);
        if (ok) return ResponseEntity.ok(Map.of("status","RESERVED","bookingId",bookingId));
        return ResponseEntity.status(409).body(Map.of("error","insufficient seats or contention"));
    }

    @PostMapping("/release-by-booking")
    public ResponseEntity<?> releaseByBooking(@RequestParam("bookingId") Long bookingId) {
        svc.releaseHold(bookingId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/release")
    public ResponseEntity<?> releaseByEvent(@PathVariable Long id, @RequestParam int seats) {
        svc.adminRelease(id, seats);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/all/events")
    public List<Event> getAllEvents(){
        return svc.getAllEvents();
    }
}
