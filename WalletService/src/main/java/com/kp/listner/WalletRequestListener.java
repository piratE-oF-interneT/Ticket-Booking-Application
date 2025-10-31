package com.kp.listner;

import com.kp.dto.WalletHoldRequest;
import com.kp.service.WalletService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class WalletRequestListener {
    private final WalletService walletService;

    @KafkaListener(topics = "${app.kafka.wallet-hold-topic}", groupId = "wallet-service-group")
    public void onHoldRequest(WalletHoldRequest req) {
        // dedupe by idempotencyKey and topic
        boolean ok = walletService.tryMarkProcessed(req.getIdempotencyKey(), "wallet.hold.request");
        if (!ok) return; // duplicate
        try {
            walletService.hold(req.getUserId(), req.getBookingId(), req.getAmount(), req.getIdempotencyKey());
        } catch (IllegalStateException ex){
            // already handled inside hold which publishes hold.failed
        }
    }
}
