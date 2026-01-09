package com.sportsvenue.booking.repository;

import com.sportsvenue.booking.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByUserId(String userId);

    List<Booking> findByUserIdAndStatus(String userId, Booking.BookingStatus status);

    Optional<Booking> findBySlotId(Long slotId);

    @Query("SELECT b FROM Booking b WHERE b.slot.id = :slotId AND b.status = 'CONFIRMED'")
    Optional<Booking> findActiveBookingBySlotId(@Param("slotId") Long slotId);
}