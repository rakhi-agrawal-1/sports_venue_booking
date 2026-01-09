package com.sportsvenue.booking.service;

import com.sportsvenue.booking.dto.BookingDto;
import com.sportsvenue.booking.entity.Booking;
import com.sportsvenue.booking.entity.Slot;
import com.sportsvenue.booking.entity.Venue;
import com.sportsvenue.booking.repository.BookingRepository;
import com.sportsvenue.booking.repository.SlotRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private SlotRepository slotRepository;

    @InjectMocks
    private BookingService bookingService;

    private Slot slot;
    private Venue venue;
    private BookingDto bookingDto;

    @BeforeEach
    void setUp() {
        venue = new Venue();
        venue.setId(1L);
        venue.setName("Test Stadium");

        slot = new Slot();
        slot.setId(1L);
        slot.setVenue(venue);
        slot.setSportCode("FOOTBALL");
        slot.setStartTime(LocalDateTime.now().plusDays(1));
        slot.setEndTime(LocalDateTime.now().plusDays(1).plusHours(2));
        slot.setIsAvailable(true);
        slot.setPrice(100.0);

        bookingDto = new BookingDto();
        bookingDto.setSlotId(1L);
        bookingDto.setUserId("user123");
        bookingDto.setUserName("John Doe");
        bookingDto.setUserEmail("john@example.com");
        bookingDto.setUserPhone("1234567890");
        bookingDto.setTotalPrice(100.0);
    }

    @Test
    void createBooking_WhenSlotAvailable_ShouldCreateBooking() {
        when(slotRepository.findByIdWithLock(1L)).thenReturn(Optional.of(slot));
        when(bookingRepository.findActiveBookingBySlotId(1L)).thenReturn(Optional.empty());
        when(bookingRepository.save(any(Booking.class))).thenAnswer(invocation -> {
            Booking booking = invocation.getArgument(0);
            booking.setId(1L);
            return booking;
        });
        when(slotRepository.save(any(Slot.class))).thenReturn(slot);

        BookingDto result = bookingService.createBooking(bookingDto);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getSlotId()).isEqualTo(1L);
        assertThat(result.getUserId()).isEqualTo("user123");
        verify(slotRepository, times(1)).findByIdWithLock(1L);
        verify(bookingRepository, times(1)).findActiveBookingBySlotId(1L);
        verify(bookingRepository, times(1)).save(any(Booking.class));
        verify(slotRepository, times(1)).save(slot);
    }

    @Test
    void createBooking_WhenSlotNotFound_ShouldThrowException() {
        when(slotRepository.findByIdWithLock(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookingService.createBooking(bookingDto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Slot not found with id: 1");
    }

    @Test
    void createBooking_WhenSlotNotAvailable_ShouldThrowException() {
        slot.setIsAvailable(false);
        when(slotRepository.findByIdWithLock(1L)).thenReturn(Optional.of(slot));

        assertThatThrownBy(() -> bookingService.createBooking(bookingDto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Slot is not available for booking");
    }

    @Test
    void createBooking_WhenSlotAlreadyBooked_ShouldThrowException() {
        Booking existingBooking = new Booking();
        existingBooking.setId(2L);
        existingBooking.setStatus(Booking.BookingStatus.CONFIRMED);

        when(slotRepository.findByIdWithLock(1L)).thenReturn(Optional.of(slot));
        when(bookingRepository.findActiveBookingBySlotId(1L)).thenReturn(Optional.of(existingBooking));

        assertThatThrownBy(() -> bookingService.createBooking(bookingDto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Slot is already booked");
    }

    @Test
    void createBooking_WhenSlotInPast_ShouldThrowException() {
        slot.setStartTime(LocalDateTime.now().minusHours(1));
        when(slotRepository.findByIdWithLock(1L)).thenReturn(Optional.of(slot));

        assertThatThrownBy(() -> bookingService.createBooking(bookingDto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Cannot book slots in the past");
    }

    @Test
    void cancelBooking_WhenBookingExistsAndValid_ShouldCancelBooking() {
        Booking booking = new Booking();
        booking.setId(1L);
        booking.setSlot(slot);
        booking.setStatus(Booking.BookingStatus.CONFIRMED);
        booking.setCreatedAt(LocalDateTime.now());

        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));
        when(bookingRepository.save(any(Booking.class))).thenReturn(booking);
        when(slotRepository.save(any(Slot.class))).thenReturn(slot);

        BookingDto result = bookingService.cancelBooking(1L);

        assertThat(result).isNotNull();
        assertThat(result.getStatus()).isEqualTo("CANCELLED");
        verify(bookingRepository, times(1)).findById(1L);
        verify(bookingRepository, times(1)).save(booking);
        verify(slotRepository, times(1)).save(slot);
    }

    @Test
    void cancelBooking_WhenBookingNotFound_ShouldThrowException() {
        when(bookingRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookingService.cancelBooking(1L))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Booking not found with id: 1");
    }

    @Test
    void cancelBooking_WhenAlreadyCancelled_ShouldThrowException() {
        Booking booking = new Booking();
        booking.setId(1L);
        booking.setStatus(Booking.BookingStatus.CANCELLED);

        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));

        assertThatThrownBy(() -> bookingService.cancelBooking(1L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Booking is already cancelled");
    }

    @Test
    void cancelBooking_WhenTooCloseToSlotTime_ShouldThrowException() {
        Booking booking = new Booking();
        booking.setId(1L);
        booking.setSlot(slot);
        booking.setStatus(Booking.BookingStatus.CONFIRMED);
        slot.setStartTime(LocalDateTime.now().plusHours(1));

        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));

        assertThatThrownBy(() -> bookingService.cancelBooking(1L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Cannot cancel booking less than 2 hours before slot time");
    }
}