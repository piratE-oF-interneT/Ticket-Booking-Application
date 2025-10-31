package com.kp.user_service.controller;

import com.kp.user_service.clients.BookingClient;
import com.kp.user_service.dto.Booking;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private  final BookingClient bookingClient;

    @GetMapping("/bookings")
    public List<Booking> getBookings(@RequestParam(name = "userId") Long userId){

        return bookingClient.getBookingByUser(userId);

    }
}
