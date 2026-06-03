package com.camerounaventure.module.booking.repository;

import com.camerounaventure.module.booking.entity.Booking;
import com.camerounaventure.shared.enums.BookingStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, String> {

    Optional<Booking> findByBookingReference(String bookingReference);

    Optional<Booking> findByIdAndDeletedFalse(String id);

    Page<Booking> findAllByUserIdAndDeletedFalse(String userId, Pageable pageable);

    Page<Booking> findAllByDeletedFalse(Pageable pageable);

    List<Booking> findAllByStatusAndExpiresAtBefore(BookingStatus status, LocalDateTime expiresAt);

    Page<Booking> findAllByDepartureDateId(String departureDateId, Pageable pageable);

    long countByDepartureDateIdAndStatusIn(String departureDateId, List<BookingStatus> statuses);

    Page<Booking> findAllByStatusAndDeletedFalse(BookingStatus status, Pageable pageable);
}
