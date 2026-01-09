package com.sportsvenue.booking.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sportsvenue.booking.dto.VenueDto;
import com.sportsvenue.booking.entity.Venue;
import com.sportsvenue.booking.repository.VenueRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureWebMvc
class VenueControllerIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private VenueRepository venueRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private MockMvc mockMvc;

    @Autowired
    public void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    @Test
    void createVenue_ShouldReturnCreatedVenue() throws Exception {
        VenueDto venueDto = new VenueDto();
        venueDto.setName("Integration Test Stadium");
        venueDto.setLocation("Test City");
        venueDto.setCapacity(500);
        venueDto.setDescription("Integration test venue");

        mockMvc.perform(post("/venues")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(venueDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Integration Test Stadium"))
                .andExpect(jsonPath("$.location").value("Test City"))
                .andExpect(jsonPath("$.capacity").value(500));

        Venue savedVenue = venueRepository.findAll().stream()
                .filter(v -> v.getName().equals("Integration Test Stadium"))
                .findFirst()
                .orElse(null);

        assertThat(savedVenue).isNotNull();
        assertThat(savedVenue.getLocation()).isEqualTo("Test City");

        if (savedVenue != null) {
            venueRepository.delete(savedVenue);
        }
    }

    @Test
    void getAllVenues_ShouldReturnVenues() throws Exception {
        Venue venue = new Venue();
        venue.setName("Test Venue");
        venue.setLocation("Test Location");
        venue.setIsActive(true);
        venue = venueRepository.save(venue);

        mockMvc.perform(get("/venues"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].name").exists());

        venueRepository.delete(venue);
    }

    @Test
    void createVenue_WithInvalidData_ShouldReturnBadRequest() throws Exception {
        VenueDto venueDto = new VenueDto();

        mockMvc.perform(post("/venues")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(venueDto)))
                .andExpect(status().isBadRequest());
    }
}