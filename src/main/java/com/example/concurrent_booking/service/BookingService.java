package com.example.concurrent_booking.service;

import com.example.concurrent_booking.enums.BokingStatus;
import com.example.concurrent_booking.response.BookingResult;
import reactor.core.publisher.Mono;

public interface BookingService {
    Mono<BokingStatus> confirmPayment(Long bookingId);
    Mono<BokingStatus> cancelBooking(Long bookingId);
    Mono<Void> releaseRoom(Long roomId);
    Mono<BookingResult> tryBookRoom(Long roomId, Long userId, String idempotencyKey);
}
