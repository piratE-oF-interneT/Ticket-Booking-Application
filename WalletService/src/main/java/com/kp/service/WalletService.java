package com.kp.service;

import com.kp.events.WalletEvent;
import com.kp.entities.ProcessedEvent;
import com.kp.entities.Wallet;
import com.kp.entities.WalletHold;
import com.kp.repository.ProcessedEventRepository;
import com.kp.repository.WalletHoldRepository;
import com.kp.repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class WalletService {
    private final WalletRepository walletRepo;
    private final WalletHoldRepository holdRepo;
    private final ProcessedEventRepository processedRepo;
    private final KafkaTemplate<String,Object> kafka;
    private final String walletEventsTopic = "wallet.events"; // or inject

    // REST / API hold (idempotent)
    @Transactional
    public WalletHold hold(Long userId, Long bookingId, Long amount, String idempotencyKey){
        // 1) dedupe by idempotencyKey if provided
        if (idempotencyKey != null) {
            Optional<WalletHold> ex = holdRepo.findByIdempotencyKey(idempotencyKey);
            if (ex.isPresent()) return ex.get();
        }
        Wallet w = walletRepo.findById(userId).orElseThrow(() -> new IllegalArgumentException("wallet not found"));
        if (w.getBalance() < amount) {
            // produce wallet.events hold.failed
            sendEvent(new WalletEvent("hold.failed", bookingId, userId, null, amount, idempotencyKey, "insufficient_funds"));
            throw new IllegalStateException("insufficient funds");
        }
        // deduct balance logically and create hold
        w.setBalance(w.getBalance() - amount);
        walletRepo.save(w);

        WalletHold hold = new WalletHold();
        hold.setUserId(userId); hold.setBookingId(bookingId); hold.setAmount(amount);
        hold.setStatus("HOLD"); hold.setIdempotencyKey(idempotencyKey);
        hold = holdRepo.save(hold);

        sendEvent(new WalletEvent("hold.success", bookingId, userId, hold.getId(), amount, idempotencyKey, null));
        return hold;
    }

    @Transactional
    public void commitHold(Long userId, Long holdId){
        WalletHold h = holdRepo.findById(holdId).orElseThrow();
        if (!"HOLD".equals(h.getStatus())) return; // idempotent
        h.setStatus("COMMITTED"); holdRepo.save(h);
        sendEvent(new WalletEvent("commit.success", h.getBookingId(), h.getUserId(), h.getId(), h.getAmount(), h.getIdempotencyKey(), null));
    }

    @Transactional
    public void refundHold(Long userId, Long holdId){
        WalletHold h = holdRepo.findById(holdId).orElseThrow();
        if ("REFUNDED".equals(h.getStatus())) return; // idempotent
        // credit back
        Wallet w = walletRepo.findById(h.getUserId()).orElseThrow();
        w.setBalance(w.getBalance() + h.getAmount()); walletRepo.save(w);

        h.setStatus("REFUNDED"); holdRepo.save(h);
        sendEvent(new WalletEvent("refund.success", h.getBookingId(), h.getUserId(), h.getId(), h.getAmount(), h.getIdempotencyKey(), null));
    }

    private void sendEvent(WalletEvent ev){
        kafka.send(walletEventsTopic, String.valueOf(ev.getBookingId()), ev);
    }

    // consumer-safe helper: insert processed_event to dedupe (called by listener)
    @Transactional
    public boolean tryMarkProcessed(String idempotencyKey, String topic){
        if (idempotencyKey == null) return true;
        ProcessedEvent pe = new ProcessedEvent();
        pe.setIdempotencyKey(idempotencyKey); pe.setTopic(topic); pe.setProcessedAt(Instant.now());
        try { processedRepo.save(pe); return true; } catch (Exception ex){ return false; }
    }
}
