package com.sportsvenue.booking.service;

import com.sportsvenue.booking.dto.VenueDto;
import com.sportsvenue.booking.entity.Venue;
import com.sportsvenue.booking.repository.VenueRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class VenueService {

    private final VenueRepository venueRepository;

    public VenueService(VenueRepository venueRepository) {
        this.venueRepository = venueRepository;
    }

    public VenueDto createVenue(VenueDto venueDto) {
        Venue venue = new Venue();
        venue.setName(venueDto.getName());
        venue.setLocation(venueDto.getLocation());
        venue.setCapacity(venueDto.getCapacity());
        venue.setDescription(venueDto.getDescription());
        venue.setIsActive(venueDto.getIsActive() != null ? venueDto.getIsActive() : true);

        Venue savedVenue = venueRepository.save(venue);
        return convertToDto(savedVenue);
    }

    @Transactional(readOnly = true)
    public List<VenueDto> getAllVenues() {
        return venueRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<VenueDto> getActiveVenues() {
        return venueRepository.findByIsActiveTrue().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public VenueDto getVenueById(Long id) {
        Venue venue = venueRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Venue not found with id: " + id));
        return convertToDto(venue);
    }

    public VenueDto updateVenue(Long id, VenueDto venueDto) {
        Venue venue = venueRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Venue not found with id: " + id));

        venue.setName(venueDto.getName());
        venue.setLocation(venueDto.getLocation());
        venue.setCapacity(venueDto.getCapacity());
        venue.setDescription(venueDto.getDescription());
        if (venueDto.getIsActive() != null) {
            venue.setIsActive(venueDto.getIsActive());
        }

        Venue updatedVenue = venueRepository.save(venue);
        return convertToDto(updatedVenue);
    }

    public void deleteVenue(Long id) {
        Venue venue = venueRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Venue not found with id: " + id));
        venueRepository.delete(venue);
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