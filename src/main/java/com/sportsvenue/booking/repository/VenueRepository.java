package com.sportsvenue.booking.repository;

import com.sportsvenue.booking.entity.Venue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface VenueRepository extends JpaRepository<Venue, Long> {

    List<Venue> findByIsActiveTrue();

    @Query("SELECT DISTINCT v FROM Venue v " +
           "JOIN v.slots s " +
           "WHERE s.sportCode = :sportCode " +
           "AND s.startTime >= :startTime " +
           "AND s.endTime <= :endTime " +
           "AND s.isAvailable = true " +
           "AND v.isActive = true")
    List<Venue> findAvailableVenuesBySportAndTimeRange(
        @Param("sportCode") String sportCode,
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime
    );
}