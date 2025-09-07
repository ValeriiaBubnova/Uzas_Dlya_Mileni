package com.example.concurrent_booking.model;

import com.example.concurrent_booking.enums.RoomType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Builder
@Data
@AllArgsConstructor
@Table("rooms")
public class Room {
    @Id
    private Long id;

    @Column("hotel_id")
    private Long hotelId;

    @Column("room_number")
    private String roomNumber;

    private RoomType type;

    private double price;

    public Room() {}
}
