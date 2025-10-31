package com.kp.repository;

import com.kp.entities.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import  java.util.*;
public interface BookingRepository extends JpaRepository<Booking, Long> {
    Optional<Booking> findByIdempotencyKeyAndUserId(String idempotencyKey , Long userId);

    List<Booking> findByUserId(Long userId);
}
