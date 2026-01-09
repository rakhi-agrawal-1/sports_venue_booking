package com.sportsvenue.booking.repository;

import com.sportsvenue.booking.entity.Slot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface SlotRepository extends JpaRepository<Slot, Long> {

    List<Slot> findByVenueIdAndIsAvailableTrue(Long venueId);

    List<Slot> findByVenueId(Long venueId);

    @Query("SELECT s FROM Slot s WHERE s.venue.id = :venueId " +
           "AND ((s.startTime < :endTime AND s.endTime > :startTime))")
    List<Slot> findOverlappingSlots(
        @Param("venueId") Long venueId,
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime
    );

    @Query("SELECT s FROM Slot s WHERE s.venue.id = :venueId " +
           "AND s.sportCode = :sportCode " +
           "AND s.startTime >= :startTime " +
           "AND s.endTime <= :endTime " +
           "AND s.isAvailable = true")
    List<Slot> findAvailableSlotsByVenueAndSportAndTimeRange(
        @Param("venueId") Long venueId,
        @Param("sportCode") String sportCode,
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Slot s WHERE s.id = :id")
    Optional<Slot> findByIdWithLock(@Param("id") Long id);
}