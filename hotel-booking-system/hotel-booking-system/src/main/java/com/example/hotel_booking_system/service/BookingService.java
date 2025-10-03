package com.example.hotel_booking_system.service;

import com.example.hotel_booking_system.entity.Booking;
import com.example.hotel_booking_system.repository.BookingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;

    public Booking createBooking(Booking booking) {
        // simple validation: check-out must be after check-in
//        if (booking.getCheckOutDate().isBefore(booking.getCheckInDate())) {
//            throw new RuntimeException("Check-out date must be after check-in date.");
//        }
        if (!booking.getCheckOutDate().isAfter(booking.getCheckInDate())) {
            throw new RuntimeException("Check-out date must be after check-in date.");
        }
        return bookingRepository.save(booking);
    }

    public List<Booking> getBookingsByEmail(String email) {
        return bookingRepository.findByEmail(email);
    }

    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }
}