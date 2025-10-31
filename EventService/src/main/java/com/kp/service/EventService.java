package com.kp.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kp.dto.EventCreateReq;
import com.kp.dto.EventDto;
import com.kp.entities.BookingEvent;
import com.kp.entities.Event;
import com.kp.entities.EventBucket;
import com.kp.entities.SeatHold;
import com.kp.repository.BookingEventRepository;
import com.kp.repository.EventBucketRepository;
import com.kp.repository.EventRepository;
import com.kp.repository.SeatHoldRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor
public class EventService {
    private final EventRepository eventRepo;
    private final EventBucketRepository bucketRepo;
    private final SeatHoldRepository holdRepo;
    private final BookingEventRepository auditRepo;
    private final KafkaTemplate<String,Object> kafka;
    private final ObjectMapper mapper = new ObjectMapper();

    @Value("${app.kafka.booking-events-topic}") private String bookingTopic;
    @Value("${event.default-buckets:16}") private int defaultBuckets;
    @Value("${event.max-probe-buckets:8}") private int maxProbeBuckets;

    public Event createEvent(EventCreateReq req) {
        int bucketCount = req.getBucketCount() == null ? defaultBuckets : req.getBucketCount();
        Event e = new Event();
        e.setTitle(req.getTitle()); e.setVenue(req.getVenue());
        e.setStartTime(req.getStartTime()); e.setEndTime(req.getEndTime());
        e.setTotalSeats(req.getTotalSeats()); e.setBucketCount(bucketCount);
        e.setPrice(req.getPrice());
        e.setLatitude(req.getLatitude());
        e.setLongitude(req.getLongitude());
        e = eventRepo.save(e);

        // create buckets
        int total = req.getTotalSeats();
        int per = total / bucketCount;
        int rem = total % bucketCount;
        List<EventBucket> buckets = new ArrayList<>(bucketCount);
        for (int i = 0; i < bucketCount; i++) {
            int seats = per + (i < rem ? 1 : 0);
            EventBucket b = new EventBucket();
            b.setEvent(e); b.setBucketIndex(i); b.setTotalSeats(seats); b.setSeatsLeft(seats);
            buckets.add(b);
        }
        bucketRepo.saveAll(buckets);
        e.setBuckets(buckets);
        return e;
    }

    public Optional<Event> findById(Long id) { return eventRepo.findById(id); }

    /**
     * Reserve probing up to maxProbeBuckets buckets.
     * Idempotent: if SeatHold exists for bookingId return true.
     */
    @Transactional
    public boolean reserveWithBuckets(Long bookingId, Long eventId, int seats, Instant expiresAt, Long userId, Long amount, String idempotencyKey) {
        // idempotency
        if (holdRepo.findByBookingId(bookingId).isPresent()) return true;

        Event ev = eventRepo.findById(eventId).orElseThrow(() -> new IllegalArgumentException("event not found"));
        int bucketCount = ev.getBucketCount();

        int attempts = Math.min(bucketCount, maxProbeBuckets);
        int start = Math.abs(Objects.hash(userId != null ? userId : bookingId, idempotencyKey == null ? bookingId : idempotencyKey)) % bucketCount;

        for (int i = 0; i < attempts; i++) {
            int idx = (start + i) % bucketCount;
            int updated = bucketRepo.decrementBucketIfAvailable(eventId, idx, seats);
            if (updated > 0) {
                // create hold pointing to this bucket
                SeatHold hold = new SeatHold();
                hold.setBookingId(bookingId); hold.setEventId(eventId); hold.setSeats(seats);
                hold.setBucketIndex(idx); hold.setExpiresAt(expiresAt);
                holdRepo.save(hold);
                // audit
                try {
                    String payload = mapper.writeValueAsString(Map.of("bookingId", bookingId, "eventId", eventId, "seats", seats, "bucketIndex", idx, "expiresAt", expiresAt.toString()));
                    BookingEvent be = new BookingEvent(); be.setBookingId(bookingId); be.setEventType("hold.created"); be.setPayload(payload);
                    auditRepo.save(be);
                } catch (Exception ignored) {}
                return true;
            }
        }
        return false;
    }

    @Transactional
    public void releaseHold(Long bookingId) {
        holdRepo.findByBookingId(bookingId).ifPresent(h -> {
            int seats = h.getSeats();
            int bucketIndex = h.getBucketIndex();
            Long eventId = h.getEventId();
            holdRepo.deleteByBookingId(bookingId);
            bucketRepo.incrementBucket(eventId, bucketIndex, seats);
            // audit + publish
            try {
                String payload = mapper.writeValueAsString(Map.of("bookingId", bookingId, "eventId", eventId, "seats", seats, "bucketIndex", bucketIndex));
                BookingEvent be = new BookingEvent();
                be.setBookingId(bookingId); be.setEventType("hold.released"); be.setPayload(payload);
                auditRepo.save(be);
            } catch (Exception ignored) {}
            kafka.send(bookingTopic, String.valueOf(eventId), Map.of("type","hold.released","bookingId",bookingId,"eventId",eventId,"seats",seats,"bucketIndex",bucketIndex));
        });
    }

    @Transactional
    public void adminRelease(Long eventId, int seats) {
        // simple: distribute seats to bucket 0
        bucketRepo.incrementBucket(eventId, 0, seats);
    }

    @Scheduled(fixedDelayString = "${holds.cleanup.ms:5000}")
    public void sweepExpiredHolds() {
        List<SeatHold> expired = holdRepo.findByExpiresAtBefore(Instant.now());
        for (SeatHold h : expired) {
            try { releaseHold(h.getBookingId()); kafka.send(bookingTopic, String.valueOf(h.getEventId()), Map.of("type","hold.expired","bookingId",h.getBookingId())); }
            catch (Exception ignored) {}
        }
    }

    @Cacheable(cacheNames = "events")
    public List<Event> getAllEvents() {
        List<Event> events = eventRepo.findAll();

        return events.stream()
                .filter(event -> event.getEndTime().isAfter(Instant.now())) // keep only future events
                .collect(Collectors.toList());
    }




}
