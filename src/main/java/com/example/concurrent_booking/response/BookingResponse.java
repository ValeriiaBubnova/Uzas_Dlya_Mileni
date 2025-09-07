package com.example.concurrent_booking.response;


import java.time.Instant;


public record BookingResponse(String status, Long bookingId, Instant expiresAt) {}