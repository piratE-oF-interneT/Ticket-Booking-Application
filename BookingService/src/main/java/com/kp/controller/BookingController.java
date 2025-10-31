package com.kp.controller;

import com.kp.dto.BookingDto;
import com.kp.dto.CreateBookingReq;
import com.kp.entities.Booking;
import com.kp.repository.BookingRepository;
import com.kp.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.common.errors.ResourceNotFoundException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {
    private final BookingService svc;

    private final BookingRepository bookingRepository;

    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody CreateBookingReq req) {
        try {
            Booking b = svc.createBooking(req);
            return ResponseEntity.accepted().body(new BookingDto(b.getId(), b.getUserId(), b.getEventId(), b.getSeats(), b.getAmount(), b.getStatus(), b.getIdempotencyKey()));
        } catch (IllegalStateException ex) {
            return ResponseEntity.status(409).body(Map.of("error", ex.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable Long id) {
        Booking b = svc.getBooking(id);
        if (b == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(new BookingDto(b.getId(), b.getUserId(), b.getEventId(), b.getSeats(), b.getAmount(), b.getStatus(), b.getIdempotencyKey()));
    }

    @GetMapping("/user")
    public List<Booking> getBookingBYUser(@RequestParam(name = "userId",required = false) Long userId){
        return bookingRepository.findByUserId(userId);
    }

}
