package com.kp.repository;

import com.kp.entities.WalletHold;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface WalletHoldRepository extends JpaRepository<WalletHold, Long> {
    Optional<WalletHold> findByIdempotencyKey(String idempotencyKey);
    Optional<WalletHold> findByBookingId(Long bookingId);
}
