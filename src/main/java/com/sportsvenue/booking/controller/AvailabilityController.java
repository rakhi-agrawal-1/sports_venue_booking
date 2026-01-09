package com.sportsvenue.booking.controller;

import com.sportsvenue.booking.dto.AvailabilityRequest;
import com.sportsvenue.booking.dto.SportDto;
import com.sportsvenue.booking.dto.VenueDto;
import com.sportsvenue.booking.service.AvailabilityService;
import com.sportsvenue.booking.service.SportsApiClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/venues")
public class AvailabilityController {

    private final AvailabilityService availabilityService;
    private final SportsApiClient sportsApiClient;

    public AvailabilityController(AvailabilityService availabilityService, SportsApiClient sportsApiClient) {
        this.availabilityService = availabilityService;
        this.sportsApiClient = sportsApiClient;
    }

    @GetMapping("/available")
    public ResponseEntity<List<VenueDto>> getAvailableVenues(@Valid AvailabilityRequest request) {
        List<VenueDto> venues = availabilityService.getAvailableVenues(request);
        return ResponseEntity.ok(venues);
    }

    @GetMapping("/sports")
    public ResponseEntity<List<SportDto>> getSports() {
        List<SportDto> sports = sportsApiClient.getAllSports();
        return ResponseEntity.ok(sports);
    }
}