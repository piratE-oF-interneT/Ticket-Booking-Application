package com.kp.service;

import com.kp.client.EventClient;
import com.kp.dto.CreateBookingReq;
import com.kp.dto.WalletHoldRequest;
import com.kp.entities.Booking;
import com.kp.repository.BookingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BookingService {
    private final BookingRepository bookingRepo;
    private final EventClient eventClient;
    private final KafkaTemplate<String,Object> kafka;

    @Value("${app.kafka.wallet-hold-topic}") private String walletHoldTopic;
    @Value("${app.kafka.wallet-events-topic}") private String walletEventsTopic;

    @Transactional
    public Booking createBooking(CreateBookingReq req) {
        // idempotency check: return existing booking if present
        Optional<Booking> existing = bookingRepo.findByIdempotencyKeyAndUserId(req.getIdempotencyKey(),req.getUserId());
        if (existing.isPresent()) return existing.get();

        // insert booking PENDING
        Booking b = new Booking();
        b.setUserId(req.getUserId());
        b.setEventId(req.getEventId());
        b.setSeats(req.getSeats());
        b.setAmount(req.getAmount());
        b.setStatus("PENDING");
        b.setIdempotencyKey(req.getIdempotencyKey());
        b = bookingRepo.save(b);

        // call Event Service reserve synchronously
        Instant expiresAt = Instant.now().plus(5, ChronoUnit.MINUTES); // hold TTL
        try {
            eventClient.reserve(req.getEventId(), b.getId(), req.getSeats(), expiresAt.toString(), req.getUserId(), req.getAmount(), req.getIdempotencyKey());
        } catch (Exception ex) {
            // reserve failed: mark booking FAILED and return
            b.setStatus("FAILED");
            b.setUpdatedAt(Instant.now());
            bookingRepo.save(b);
            throw new IllegalStateException("seat reservation failed: " + ex.getMessage());
        }

        // publish wallet.hold.request
        WalletHoldRequest wh = new WalletHoldRequest(b.getId(), b.getUserId(), b.getEventId(), b.getSeats(), b.getAmount(), b.getIdempotencyKey(), expiresAt.toString());
        kafka.send(walletHoldTopic, String.valueOf(b.getEventId()), wh);

        return b;
    }

    public Booking getBooking(Long id) {
        return bookingRepo.findById(id).orElse(null);
    }

    @Transactional
    public void finalizeOnHoldSuccess(Long bookingId, Long holdId) {
        Booking b = bookingRepo.findById(bookingId).orElseThrow();
        if ("CONFIRMED".equals(b.getStatus())) return; // idempotent
        b.setStatus("CONFIRMED");
        b.setUpdatedAt(Instant.now());
        bookingRepo.save(b);
    }

    @Transactional
    public void handleHoldFailed(Long bookingId, String reason) {
        Booking b = bookingRepo.findById(bookingId).orElse(null);
        if (b == null) return;
        if ("FAILED".equals(b.getStatus()) || "CONFIRMED".equals(b.getStatus())) return;
        b.setStatus("FAILED");
        b.setUpdatedAt(Instant.now());
        bookingRepo.save(b);
        // call Event Service to release hold
        try { eventClient.releaseByBooking(bookingId); } catch (Exception ignored) {}
    }
}
