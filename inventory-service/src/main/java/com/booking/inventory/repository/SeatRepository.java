package com.booking.inventory.repository;

import com.booking.inventory.entity.Seat;
import com.booking.inventory.entity.SeatStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface SeatRepository extends JpaRepository<Seat, Long> {

    List<Seat> findByEventId(Long eventId);

    List<Seat> findByEventIdAndStatus(Long eventId, SeatStatus status);

    Optional<Seat> findByEventIdAndSeatNumber(Long eventId, String seatNumber);
    List<Seat> findByStatusAndLockedUntilBefore(String status, LocalDateTime time);
}