package com.example.concurrent_booking.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookingRequest {
    private Long roomId;
    private Long userId;
    private String idempotencyKey;
}
