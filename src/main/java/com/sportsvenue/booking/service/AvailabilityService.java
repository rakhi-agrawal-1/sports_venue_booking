package com.sportsvenue.booking.service;

import com.sportsvenue.booking.dto.AvailabilityRequest;
import com.sportsvenue.booking.dto.VenueDto;
import com.sportsvenue.booking.entity.Venue;
import com.sportsvenue.booking.repository.VenueRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class AvailabilityService {

    private final VenueRepository venueRepository;
    private final SportsApiClient sportsApiClient;

    public AvailabilityService(VenueRepository venueRepository, SportsApiClient sportsApiClient) {
        this.venueRepository = venueRepository;
        this.sportsApiClient = sportsApiClient;
    }

    public List<VenueDto> getAvailableVenues(AvailabilityRequest request) {
        if (!sportsApiClient.isValidSportCode(request.getSportCode())) {
            throw new IllegalArgumentException("Invalid sport code: " + request.getSportCode());
        }

        if (!request.getEndTime().isAfter(request.getStartTime())) {
            throw new IllegalArgumentException("End time must be after start time");
        }

        List<Venue> availableVenues = venueRepository.findAvailableVenuesBySportAndTimeRange(
            request.getSportCode(),
            request.getStartTime(),
            request.getEndTime()
        );

        return availableVenues.stream()
            .map(this::convertToDto)
            .collect(Collectors.toList());
    }

    private VenueDto convertToDto(Venue venue) {
        VenueDto dto = new VenueDto();
        dto.setId(venue.getId());
        dto.setName(venue.getName());
        dto.setLocation(venue.getLocation());
        dto.setCapacity(venue.getCapacity());
        dto.setDescription(venue.getDescription());
        dto.setIsActive(venue.getIsActive());
        return dto;
    }
}