package com.sportsvenue.booking.service;

import com.sportsvenue.booking.dto.VenueDto;
import com.sportsvenue.booking.entity.Venue;
import com.sportsvenue.booking.repository.VenueRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VenueServiceTest {

    @Mock
    private VenueRepository venueRepository;

    @InjectMocks
    private VenueService venueService;

    private Venue venue;
    private VenueDto venueDto;

    @BeforeEach
    void setUp() {
        venue = new Venue();
        venue.setId(1L);
        venue.setName("Test Stadium");
        venue.setLocation("Test City");
        venue.setCapacity(1000);
        venue.setIsActive(true);

        venueDto = new VenueDto();
        venueDto.setName("Test Stadium");
        venueDto.setLocation("Test City");
        venueDto.setCapacity(1000);
        venueDto.setIsActive(true);
    }

    @Test
    void createVenue_ShouldReturnCreatedVenue() {
        when(venueRepository.save(any(Venue.class))).thenReturn(venue);

        VenueDto result = venueService.createVenue(venueDto);

        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Test Stadium");
        assertThat(result.getLocation()).isEqualTo("Test City");
        verify(venueRepository, times(1)).save(any(Venue.class));
    }

    @Test
    void getAllVenues_ShouldReturnAllVenues() {
        when(venueRepository.findAll()).thenReturn(Arrays.asList(venue));

        List<VenueDto> result = venueService.getAllVenues();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Test Stadium");
        verify(venueRepository, times(1)).findAll();
    }

    @Test
    void getVenueById_WhenVenueExists_ShouldReturnVenue() {
        when(venueRepository.findById(1L)).thenReturn(Optional.of(venue));

        VenueDto result = venueService.getVenueById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        verify(venueRepository, times(1)).findById(1L);
    }

    @Test
    void getVenueById_WhenVenueDoesNotExist_ShouldThrowException() {
        when(venueRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> venueService.getVenueById(1L))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Venue not found with id: 1");
    }

    @Test
    void updateVenue_WhenVenueExists_ShouldReturnUpdatedVenue() {
        VenueDto updateDto = new VenueDto();
        updateDto.setName("Updated Stadium");
        updateDto.setLocation("Updated City");

        when(venueRepository.findById(1L)).thenReturn(Optional.of(venue));
        when(venueRepository.save(any(Venue.class))).thenReturn(venue);

        VenueDto result = venueService.updateVenue(1L, updateDto);

        assertThat(result).isNotNull();
        verify(venueRepository, times(1)).findById(1L);
        verify(venueRepository, times(1)).save(venue);
    }

    @Test
    void deleteVenue_WhenVenueExists_ShouldDeleteVenue() {
        when(venueRepository.findById(1L)).thenReturn(Optional.of(venue));

        venueService.deleteVenue(1L);

        verify(venueRepository, times(1)).findById(1L);
        verify(venueRepository, times(1)).delete(venue);
    }
}