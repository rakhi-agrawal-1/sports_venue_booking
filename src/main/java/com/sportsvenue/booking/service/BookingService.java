package com.sportsvenue.booking.service;

import com.sportsvenue.booking.dto.BookingDto;
import com.sportsvenue.booking.entity.Booking;
import com.sportsvenue.booking.entity.Slot;
import com.sportsvenue.booking.repository.BookingRepository;
import com.sportsvenue.booking.repository.SlotRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final SlotRepository slotRepository;

    public BookingService(BookingRepository bookingRepository, SlotRepository slotRepository) {
        this.bookingRepository = bookingRepository;
        this.slotRepository = slotRepository;
    }

    @Transactional
    public BookingDto createBooking(BookingDto bookingDto) {
        Optional<Slot> slotOpt = slotRepository.findByIdWithLock(bookingDto.getSlotId());

        if (slotOpt.isEmpty()) {
            throw new IllegalArgumentException("Slot not found with id: " + bookingDto.getSlotId());
        }

        Slot slot = slotOpt.get();

        if (!slot.getIsAvailable()) {
            throw new IllegalArgumentException("Slot is not available for booking");
        }

        Optional<Booking> existingBooking = bookingRepository.findActiveBookingBySlotId(slot.getId());
        if (existingBooking.isPresent()) {
            throw new IllegalArgumentException("Slot is already booked");
        }

        if (slot.getStartTime().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Cannot book slots in the past");
        }

        Booking booking = new Booking();
        booking.setSlot(slot);
        booking.setUserId(bookingDto.getUserId());
        booking.setUserName(bookingDto.getUserName());
        booking.setUserEmail(bookingDto.getUserEmail());
        booking.setUserPhone(bookingDto.getUserPhone());
        booking.setTotalPrice(bookingDto.getTotalPrice() != null ? bookingDto.getTotalPrice() : slot.getPrice());
        booking.setNotes(bookingDto.getNotes());
        booking.setStatus(Booking.BookingStatus.CONFIRMED);

        slot.setIsAvailable(false);
        slotRepository.save(slot);

        Booking savedBooking = bookingRepository.save(booking);
        return convertToDto(savedBooking);
    }

    @Transactional(readOnly = true)
    public List<BookingDto> getUserBookings(String userId) {
        return bookingRepository.findByUserId(userId).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public BookingDto getBookingById(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found with id: " + id));
        return convertToDto(booking);
    }

    @Transactional
    public BookingDto cancelBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found with id: " + bookingId));

        if (booking.getStatus() == Booking.BookingStatus.CANCELLED) {
            throw new IllegalArgumentException("Booking is already cancelled");
        }

        if (booking.getSlot().getStartTime().isBefore(LocalDateTime.now().plusHours(2))) {
            throw new IllegalArgumentException("Cannot cancel booking less than 2 hours before slot time");
        }

        booking.setStatus(Booking.BookingStatus.CANCELLED);
        booking.setCancelledAt(LocalDateTime.now());

        Slot slot = booking.getSlot();
        slot.setIsAvailable(true);
        slotRepository.save(slot);

        Booking updatedBooking = bookingRepository.save(booking);
        return convertToDto(updatedBooking);
    }

    private BookingDto convertToDto(Booking booking) {
        BookingDto dto = new BookingDto();
        dto.setId(booking.getId());
        dto.setSlotId(booking.getSlot().getId());
        dto.setUserId(booking.getUserId());
        dto.setUserName(booking.getUserName());
        dto.setUserEmail(booking.getUserEmail());
        dto.setUserPhone(booking.getUserPhone());
        dto.setTotalPrice(booking.getTotalPrice());
        dto.setNotes(booking.getNotes());
        dto.setCreatedAt(booking.getCreatedAt());
        dto.setUpdatedAt(booking.getUpdatedAt());
        dto.setStatus(booking.getStatus().toString());
        dto.setVenueName(booking.getSlot().getVenue().getName());
        dto.setSportCode(booking.getSlot().getSportCode());
        dto.setSlotStartTime(booking.getSlot().getStartTime());
        dto.setSlotEndTime(booking.getSlot().getEndTime());
        return dto;
    }
}