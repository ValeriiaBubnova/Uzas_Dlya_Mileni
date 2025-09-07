package com.example.concurrent_booking.response;

import com.example.concurrent_booking.enums.BokingStatus;

import java.time.Instant;

public record BookingResult(BokingStatus status, Long bookingId, Instant expiresAt) {}

