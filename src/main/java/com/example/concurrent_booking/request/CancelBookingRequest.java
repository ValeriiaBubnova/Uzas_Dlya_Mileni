package com.example.concurrent_booking.request;

import lombok.Data;

@Data
public class CancelBookingRequest {
    private Long bookingId;
}
