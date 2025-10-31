package com.kp.service;


import com.kp.events.WalletEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class WalletEventsConsumer {
    private final BookingService bookingService;

    @KafkaListener(topics = "${app.kafka.wallet-events-topic}", groupId = "booking-service-group")
    public void onWalletEvent(WalletEvent ev) {
        if ("hold.success".equals(ev.getType())) {
            bookingService.finalizeOnHoldSuccess(ev.getBookingId(), ev.getHoldId());
        } else if ("hold.failed".equals(ev.getType())) {
            bookingService.handleHoldFailed(ev.getBookingId(), ev.getReason());
        }
    }
}

