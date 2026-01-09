package com.sportsvenue.booking.service;

import com.sportsvenue.booking.dto.SlotDto;
import com.sportsvenue.booking.entity.Slot;
import com.sportsvenue.booking.entity.Venue;
import com.sportsvenue.booking.repository.SlotRepository;
import com.sportsvenue.booking.repository.VenueRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class SlotService {

    private final SlotRepository slotRepository;
    private final VenueRepository venueRepository;

    public SlotService(SlotRepository slotRepository, VenueRepository venueRepository) {
        this.slotRepository = slotRepository;
        this.venueRepository = venueRepository;
    }

    public SlotDto createSlot(SlotDto slotDto) {
        if (!slotDto.getEndTime().isAfter(slotDto.getStartTime())) {
            throw new IllegalArgumentException("End time must be after start time");
        }

        List<Slot> overlappingSlots = slotRepository.findOverlappingSlots(
            slotDto.getVenueId(),
            slotDto.getStartTime(),
            slotDto.getEndTime()
        );

        if (!overlappingSlots.isEmpty()) {
            throw new IllegalArgumentException("Slot overlaps with existing slots for this venue");
        }

        Venue venue = venueRepository.findById(slotDto.getVenueId())
                .orElseThrow(() -> new RuntimeException("Venue not found with id: " + slotDto.getVenueId()));

        Slot slot = new Slot();
        slot.setVenue(venue);
        slot.setSportCode(slotDto.getSportCode());
        slot.setStartTime(slotDto.getStartTime());
        slot.setEndTime(slotDto.getEndTime());
        slot.setPrice(slotDto.getPrice());
        slot.setIsAvailable(slotDto.getIsAvailable() != null ? slotDto.getIsAvailable() : true);
        slot.setMaxParticipants(slotDto.getMaxParticipants());

        Slot savedSlot = slotRepository.save(slot);
        return convertToDto(savedSlot);
    }

    @Transactional(readOnly = true)
    public List<SlotDto> getSlotsByVenue(Long venueId) {
        return slotRepository.findByVenueId(venueId).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<SlotDto> getAvailableSlotsByVenue(Long venueId) {
        return slotRepository.findByVenueIdAndIsAvailableTrue(venueId).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public SlotDto getSlotById(Long id) {
        Slot slot = slotRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Slot not found with id: " + id));
        return convertToDto(slot);
    }

    public void deleteSlot(Long id) {
        Slot slot = slotRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Slot not found with id: " + id));

        if (slot.getBooking() != null) {
            throw new IllegalArgumentException("Cannot delete a slot that has an active booking");
        }

        slotRepository.delete(slot);
    }

    private SlotDto convertToDto(Slot slot) {
        SlotDto dto = new SlotDto();
        dto.setId(slot.getId());
        dto.setVenueId(slot.getVenue().getId());
        dto.setSportCode(slot.getSportCode());
        dto.setStartTime(slot.getStartTime());
        dto.setEndTime(slot.getEndTime());
        dto.setPrice(slot.getPrice());
        dto.setIsAvailable(slot.getIsAvailable());
        dto.setMaxParticipants(slot.getMaxParticipants());
        dto.setVenueName(slot.getVenue().getName());
        return dto;
    }
}