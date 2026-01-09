package com.sportsvenue.booking.controller;

import com.sportsvenue.booking.dto.SlotDto;
import com.sportsvenue.booking.service.SlotService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/venues/{venueId}/slots")
public class SlotController {

    private final SlotService slotService;

    public SlotController(SlotService slotService) {
        this.slotService = slotService;
    }

    @PostMapping
    public ResponseEntity<SlotDto> createSlot(@PathVariable Long venueId, @Valid @RequestBody SlotDto slotDto) {
        slotDto.setVenueId(venueId);
        SlotDto createdSlot = slotService.createSlot(slotDto);
        return new ResponseEntity<>(createdSlot, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<SlotDto>> getSlotsByVenue(@PathVariable Long venueId) {
        List<SlotDto> slots = slotService.getSlotsByVenue(venueId);
        return ResponseEntity.ok(slots);
    }

    @GetMapping("/{slotId}")
    public ResponseEntity<SlotDto> getSlotById(@PathVariable Long venueId, @PathVariable Long slotId) {
        SlotDto slot = slotService.getSlotById(slotId);
        if (!slot.getVenueId().equals(venueId)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(slot);
    }

    @DeleteMapping("/{slotId}")
    public ResponseEntity<Void> deleteSlot(@PathVariable Long venueId, @PathVariable Long slotId) {
        SlotDto slot = slotService.getSlotById(slotId);
        if (!slot.getVenueId().equals(venueId)) {
            return ResponseEntity.notFound().build();
        }
        slotService.deleteSlot(slotId);
        return ResponseEntity.noContent().build();
    }
}