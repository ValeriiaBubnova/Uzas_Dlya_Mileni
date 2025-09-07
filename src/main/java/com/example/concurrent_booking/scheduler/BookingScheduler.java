package com.example.concurrent_booking.scheduler;

import com.example.concurrent_booking.repositories.BookingRepository;
import com.example.concurrent_booking.service.BookingServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

    @Slf4j
    @Component
    @RequiredArgsConstructor
    public class BookingScheduler {

        private final BookingRepository bookingRepository;
        private final BookingServiceImpl bookingServiceImpl;

        @Scheduled(fixedDelay = 30000)
        public void cancelExpiredBookings() {
            bookingRepository.findExpiredBookings()
                    .flatMap(booking -> {
                        log.info("Автоматическая отмена истекшего бронирования id={}", booking.getId());
                        return bookingServiceImpl.cancelBooking(booking.getId());
                    })
                    .onErrorContinue((ex, obj) -> log.error("Ошибка при отмене: {}", ex.getMessage()))
                    .subscribe();
        }
    }