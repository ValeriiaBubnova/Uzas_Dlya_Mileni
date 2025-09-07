package com.example.concurrent_booking.repositories;

import com.example.concurrent_booking.model.Booking;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

public interface BookingRepository extends ReactiveCrudRepository<Booking, Long> {

    @Query("SELECT * FROM bookings WHERE status = 'BOOKED' AND expires_at < NOW()")
    Flux<Booking> findExpiredBookings();
}
