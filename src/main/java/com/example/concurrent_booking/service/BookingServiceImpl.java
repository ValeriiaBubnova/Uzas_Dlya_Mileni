package com.example.concurrent_booking.service;

import com.example.concurrent_booking.enums.BokingStatus;
import com.example.concurrent_booking.model.Booking;
import com.example.concurrent_booking.repositories.BookingRepository;
import com.example.concurrent_booking.response.BookingResult;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private static final int MAX_PERMITS = 1;
    private static final Duration TTL = Duration.ofMinutes(5);

    private final ReactiveStringRedisTemplate redis;
    private final BookingRepository bookingRepository;
    private final MeterRegistry meterRegistry;

    @Override
    public Mono<BookingResult> tryBookRoom(Long roomId, Long userId, String idempotencyKey) {
        String key = "semaphore:room:" + roomId;

        return redis.opsForValue().increment(key)
                .flatMap(count -> {
                    if (count == 1L) {
                        return redis.expire(key, TTL).thenReturn(count);
                    }
                    return Mono.just(count);
                })
                .flatMap(count -> {
                    if (count > MAX_PERMITS) {
                        log.warn("Бронирование отменено: комната {} занята", roomId);
                        meterRegistry.counter("booking.failure").increment();
                        return redis.opsForValue().decrement(key)
                                .thenReturn(new BookingResult(BokingStatus.CANCELLED, null, null));
                    }

                    OffsetDateTime now = OffsetDateTime.now();
                    Instant expiresAt = now.plus(TTL).toInstant();

                    Booking booking = Booking.builder()
                            .userId(userId)
                            .roomId(roomId)
                            .status(BokingStatus.BOOKED)
                            .expiresAt(now)
                            .build();

                    log.info("Бронирование создано: комната={}, юзер={}", roomId, userId);
                    meterRegistry.counter("booking.success").increment();

                    return bookingRepository.save(booking)
                            .map(saved -> new BookingResult(
                                    BokingStatus.BOOKED,
                                    saved.getId(),
                                    expiresAt
                            ));
                })
                .onErrorResume(ex -> {
                    log.error("Ошибка при бронировании комнаты {} пользователем {}: {}", roomId, userId, ex.getMessage());
                    meterRegistry.counter("booking.error").increment();
                    return Mono.just(new BookingResult(BokingStatus.CANCELLED, null, null));
                });
    }

    @Override
    public Mono<BokingStatus> confirmPayment(Long bookingId) {
        return bookingRepository.findById(bookingId)
                .flatMap(booking -> {
                    booking.setStatus(BokingStatus.PAID);
                    log.info("Бронирование оплачено: id={}", bookingId);
                    return bookingRepository.save(booking)
                            .then(releaseRoom(booking.getRoomId()))
                            .thenReturn(BokingStatus.PAID);
                })
                .switchIfEmpty(Mono.defer(() -> {
                    log.warn("Бронирование не найдено для подтверждения оплаты: id={}", bookingId);
                    return Mono.just(BokingStatus.CANCELLED);
                }));
    }

    @Override
    public Mono<BokingStatus> cancelBooking(Long bookingId) {
        return bookingRepository.findById(bookingId)
                .flatMap(booking -> {
                    booking.setStatus(BokingStatus.CANCELLED);
                    log.warn("Бронирование отменено: id={}", bookingId);
                    return bookingRepository.save(booking)
                            .then(releaseRoom(booking.getRoomId()))
                            .thenReturn(BokingStatus.CANCELLED);
                })
                .switchIfEmpty(Mono.defer(() -> {
                    log.warn("Бронирование не найдено для отмены: id={}", bookingId);
                    return Mono.just(BokingStatus.CANCELLED);
                }));
    }

    @Override
    public Mono<Void> releaseRoom(Long roomId) {
        String key = "semaphore:room:" + roomId;
        return redis.opsForValue().decrement(key)
                .doOnNext(val -> log.debug("Освобожден слот в Redis: комната={}, осталось={}", roomId, val))
                .then();
    }
}