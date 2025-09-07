package com.example.concurrent_booking.model;

import com.example.concurrent_booking.enums.BokingStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.OffsetDateTime;
@Data
@Builder
@AllArgsConstructor
@Table("bookings")
public class Booking {

    @Id
    private Long id;

    private Long userId;

    private Long roomId;

    private BokingStatus status;

    private OffsetDateTime checkOut;

    private OffsetDateTime createdAt;

    private OffsetDateTime expiresAt;

    public Booking() {}
}
