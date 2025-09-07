package com.example.concurrent_booking.repositories;

import com.example.concurrent_booking.model.Hotel;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface HotelRepository extends ReactiveCrudRepository<Hotel, Long> {
}
