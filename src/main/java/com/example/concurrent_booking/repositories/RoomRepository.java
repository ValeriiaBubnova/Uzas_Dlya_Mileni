package com.example.concurrent_booking.repositories;

import com.example.concurrent_booking.model.Room;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface RoomRepository extends ReactiveCrudRepository<Room, Long> {
}
