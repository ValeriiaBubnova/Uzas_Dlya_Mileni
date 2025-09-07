package com.example.concurrent_booking.controller;


import com.example.concurrent_booking.enums.BokingStatus;
import com.example.concurrent_booking.request.BookingRequest;
import com.example.concurrent_booking.response.BookingResponse;
import com.example.concurrent_booking.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/book")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping
    public Mono<ResponseEntity<BookingResponse>> bookRoom(@RequestBody BookingRequest request) {
        return bookingService.tryBookRoom(
                        request.getRoomId(),
                        request.getUserId(),
                        request.getIdempotencyKey()
                )
                .map(result -> switch (result.status()) {
                    case BOOKED -> ResponseEntity.ok(new BookingResponse(
                            result.status().name(),
                            result.bookingId(),
                            result.expiresAt()
                    ));
                    case CANCELLED -> ResponseEntity.status(409).body(new BookingResponse(
                            result.status().name(),
                            null,
                            null
                    ));
                    case PAID, EXPIRED -> ResponseEntity.status(500).body(new BookingResponse(
                            result.status().name(),
                            null,
                            null
                    ));
                });
    }

    @PostMapping("/cancel/{bookingId}")
    public Mono<ResponseEntity<BookingResponse>> cancelBooking(@PathVariable Long bookingId) {
        return bookingService.cancelBooking(bookingId)
                .map(status -> {
                    if (status == BokingStatus.CANCELLED) {
                        return ResponseEntity.ok(new BookingResponse(
                                status.name(),
                                bookingId,
                                null
                        ));
                    } else {
                        return ResponseEntity.status(500).body(new BookingResponse(
                                status.name(),
                                bookingId,
                                null
                        ));
                    }
                });
    }
}
