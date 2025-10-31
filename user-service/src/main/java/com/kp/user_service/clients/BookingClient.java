package com.kp.user_service.clients;

import com.kp.user_service.dto.Booking;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "BookingService")
public interface BookingClient {
    @GetMapping("/api/bookings/user")
    List<Booking> getBookingByUser(@RequestParam(name = "userId", required = true) Long userId);
}
