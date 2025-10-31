package com.kp.repository;


import com.kp.entities.SeatHold;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface SeatHoldRepository extends JpaRepository<SeatHold, Long> {
    Optional<SeatHold> findByBookingId(Long bookingId);
    List<SeatHold> findByExpiresAtBefore(Instant instant);
    void deleteByBookingId(Long bookingId);
}

